'use strict';
const http = require('node:http');
const crypto = require('node:crypto');
const path = require('node:path');
const { Store } = require('./store');
const { assess } = require('./triage');
const { createUnoRouterClient } = require('./unorouter');

const MAX_BODY_BYTES = 100 * 1024;

class HttpError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

const isBool = (v) => typeof v === 'boolean';
const isStr = (v) => typeof v === 'string' && v.trim().length > 0;
const PLAN_TIERS = ['CORE', 'PLUS'];

function readJson(req) {
  return new Promise((resolve, reject) => {
    let size = 0;
    const chunks = [];
    req.on('data', (c) => {
      size += c.length;
      if (size > MAX_BODY_BYTES) {
        reject(new HttpError(413, 'Payload too large'));
        req.destroy();
        return;
      }
      chunks.push(c);
    });
    req.on('end', () => {
      if (!chunks.length) return resolve({});
      try {
        resolve(JSON.parse(Buffer.concat(chunks).toString('utf8')));
      } catch {
        reject(new HttpError(400, 'Body must be valid JSON'));
      }
    });
    req.on('error', reject);
  });
}

function createApp({ store, token = process.env.API_TOKEN, alertTimings, logger = console,
  unoRouter = createUnoRouterClient({ logger }) } = {}) {
  const timings = alertTimings || { acknowledgedMs: 1400, bayAssignedMs: 3200 };

  const alertView = (a) => {
    const elapsed = Date.now() - a.createdAt;
    const stage = elapsed >= timings.bayAssignedMs ? 'BAY_ASSIGNED'
      : elapsed >= timings.acknowledgedMs ? 'ACKNOWLEDGED' : 'SENT';
    return { id: a.id, hospitalId: a.hospitalId, doctorId: a.doctorId ?? null, stage, bay: stage === 'BAY_ASSIGNED' ? 'ER Bay 4' : null };
  };

  // [method, regex, handler(ctx)] — ctx: { params, body, data }
  const routes = [
    ['GET', /^\/api\/hospitals$/, ({ data }) => data.hospitals],
    ['GET', /^\/api\/doctors$/, ({ data }) => data.doctors],
    ['PUT', /^\/api\/doctors\/([\w-]+)\/follow$/, ({ params, body, data, save }) => {
      if (!isBool(body.followed)) throw new HttpError(400, '`followed` (boolean) is required');
      const doc = data.doctors.find((d) => d.id === params[0]);
      if (!doc) throw new HttpError(404, 'Doctor not found');
      doc.isFollowed = body.followed;
      save();
      return doc;
    }],
    ['GET', /^\/api\/recovery-plan$/, ({ data }) => data.recoveryPlan],
    ['PUT', /^\/api\/medications\/([\w-]+)$/, ({ params, body, data, save }) => {
      if (!isBool(body.isTaken)) throw new HttpError(400, '`isTaken` (boolean) is required');
      const med = data.recoveryPlan.medications.find((m) => m.id === params[0]);
      if (!med) throw new HttpError(404, 'Medication not found');
      med.isTaken = body.isTaken;
      save();
      return med;
    }],
    ['PUT', /^\/api\/activities\/([\w-]+)$/, ({ params, body, data, save }) => {
      if (!isBool(body.isCompleted)) throw new HttpError(400, '`isCompleted` (boolean) is required');
      const item = data.recoveryPlan.activityChecklist.find((a) => a.id === params[0]);
      if (!item) throw new HttpError(404, 'Activity not found');
      item.isCompleted = body.isCompleted;
      save();
      return item;
    }],
    ['GET', /^\/api\/profile$/, ({ data }) => data.userProfile],
    ['PUT', /^\/api\/profile$/, ({ body, data, save }) => {
      const p = body;
      if (!isStr(p.name) || !Number.isInteger(p.age) || p.age < 0 || p.age > 130 || !isStr(p.location)
        || !PLAN_TIERS.includes(p.planTier) || !isBool(p.personalizationConsent)) {
        throw new HttpError(400, 'Invalid profile');
      }
      data.userProfile = {
        name: p.name, age: p.age, location: p.location, planTier: p.planTier, personalizationConsent: p.personalizationConsent,
      };
      save();
      return data.userProfile;
    }],
    ['POST', /^\/api\/triage\/assess$/, async ({ body, data }) => {
      if (!isStr(body.query) || body.query.length > 1000) throw new HttpError(400, '`query` (1-1000 chars) is required');
      const query = body.query.trim();
      const localAssessment = assess(query, data.hospitals);
      if (localAssessment.isRedFlag) {
        if (logger && typeof logger.info === 'function') {
          logger.info('[triage] local emergency screening priority; UnoRouter not called');
        }
        return localAssessment;
      }
      try {
        const assessment = await unoRouter.assess(query, data.hospitals);
        if (!assessment && logger && typeof logger.warn === 'function') {
          logger.warn('[triage] UnoRouter unavailable or rejected the response; local fallback returned');
        }
        return assessment || localAssessment;
      } catch {
        if (logger && typeof logger.warn === 'function') {
          logger.warn('[triage] UnoRouter client error; local fallback returned');
        }
        return localAssessment;
      }
    }],
    ['POST', /^\/api\/pre-arrival-alerts$/, ({ body, data, save }) => {
      if (!isStr(body.hospitalId) || !data.hospitals.some((h) => h.id === body.hospitalId)) {
        throw new HttpError(400, 'Valid `hospitalId` is required');
      }
      if (body.doctorId != null && !data.doctors.some((d) => d.id === body.doctorId)) {
        throw new HttpError(400, 'Unknown `doctorId`');
      }
      const alert = { id: crypto.randomUUID(), hospitalId: body.hospitalId, doctorId: body.doctorId ?? null, createdAt: Date.now() };
      data.preArrivalAlerts.push(alert);
      save();
      return { status: 201, body: alertView(alert) };
    }],
    ['GET', /^\/api\/pre-arrival-alerts\/([\w-]+)$/, ({ params, data }) => {
      const alert = data.preArrivalAlerts.find((a) => a.id === params[0]);
      if (!alert) throw new HttpError(404, 'Alert not found');
      return alertView(alert);
    }],
    ['GET', /^\/api\/consultations$/, ({ data }) =>
      [...data.consultations].sort((a, b) => b.recordedAt - a.recordedAt).map((c) => c.summary)],
    // Idempotent: the app generates the id, so retrying an offline upload never duplicates a record.
    ['PUT', /^\/api\/consultations\/([\w-]+)$/, ({ params, body, data, save }) => {
      const s = body.summary;
      if (!isStr(body.doctorId) || !Number.isInteger(body.durationSeconds) || body.durationSeconds < 0
        || !s || !isStr(s.doctorName) || !Array.isArray(s.ePrescriptionItems)) {
        throw new HttpError(400, 'Invalid consultation');
      }
      const existing = data.consultations.find((c) => c.id === params[0]);
      const record = { id: params[0], doctorId: body.doctorId, durationSeconds: body.durationSeconds, summary: s, recordedAt: existing?.recordedAt ?? Date.now() };
      if (existing) Object.assign(existing, record); else data.consultations.push(record);
      save();
      return { status: existing ? 200 : 201, body: s };
    }],
  ];

  return async function handler(req, res) {
    const send = (status, payload) => {
      const text = JSON.stringify(payload);
      res.writeHead(status, { 'Content-Type': 'application/json; charset=utf-8', 'Content-Length': Buffer.byteLength(text), 'Cache-Control': 'no-store' });
      res.end(text);
    };
    try {
      const { pathname } = new URL(req.url, 'http://localhost');
      if (req.method === 'GET' && pathname === '/api/health') return send(200, { status: 'ok' });

      if (token) {
        const supplied = Buffer.from(req.headers.authorization || '');
        const expected = Buffer.from(`Bearer ${token}`);
        if (supplied.length !== expected.length || !crypto.timingSafeEqual(supplied, expected)) {
          throw new HttpError(401, 'Unauthorized');
        }
      }

      let pathMatched = false;
      for (const [method, re, fn] of routes) {
        const m = re.exec(pathname);
        if (!m) continue;
        pathMatched = true;
        if (method !== req.method) continue;
        const body = method === 'GET' ? {} : await readJson(req);
        const out = await fn({ params: m.slice(1), body, data: store.data, save: () => store.save() });
        if (out && typeof out === 'object' && 'status' in out && 'body' in out) return send(out.status, out.body);
        return send(200, out);
      }
      throw new HttpError(pathMatched ? 405 : 404, pathMatched ? 'Method not allowed' : 'Not found');
    } catch (err) {
      if (err instanceof HttpError) return send(err.status, { error: err.message });
      console.error(err);
      return send(500, { error: 'Internal server error' });
    }
  };
}

if (require.main === module) {
  const port = Number(process.env.PORT) || 3000;
  const store = new Store(process.env.DB_FILE || path.join(__dirname, 'data', 'db.json')).load();
  http.createServer(createApp({ store })).listen(port, '0.0.0.0', () => {
    console.log(`Cure Connect API listening on :${port}${process.env.API_TOKEN ? ' (bearer auth on)' : ' (no auth — set API_TOKEN)'}`);
  });
}

module.exports = { createApp };
