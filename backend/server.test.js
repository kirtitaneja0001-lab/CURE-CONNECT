'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const http = require('node:http');
const os = require('node:os');
const path = require('node:path');
const fs = require('node:fs');
const { Store } = require('./store');
const { createApp } = require('./server');
const { createUnoRouterClient } = require('./unorouter');

async function withServer(opts, fn) {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'cc-'));
  const store = new Store(path.join(dir, 'db.json')).load();
  const server = http.createServer(createApp({ store, ...opts }));
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  const base = `http://127.0.0.1:${server.address().port}`;
  const call = async (method, url, body, headers = {}) => {
    const res = await fetch(base + url, {
      method, headers: { 'Content-Type': 'application/json', ...headers }, body: body === undefined ? undefined : JSON.stringify(body),
    });
    return { status: res.status, json: await res.json() };
  };
  try { await fn(call, store, base); } finally { server.close(); fs.rmSync(dir, { recursive: true, force: true }); }
}

test('lists hospitals, doctors, recovery plan, profile', () => withServer({}, async (call) => {
  assert.equal((await call('GET', '/api/hospitals')).json.length, 4);
  assert.equal((await call('GET', '/api/doctors')).json.length, 6);
  assert.equal((await call('GET', '/api/recovery-plan')).json.medications.length, 4);
  assert.equal((await call('GET', '/api/profile')).json.planTier, 'PLUS');
}));

test('follow / medication / activity updates persist and validate', () => withServer({}, async (call, store) => {
  assert.equal((await call('PUT', '/api/doctors/dr_marcus_vance/follow', { followed: true })).json.isFollowed, true);
  assert.equal(store.data.doctors.find((d) => d.id === 'dr_marcus_vance').isFollowed, true);
  assert.equal((await call('PUT', '/api/doctors/nope/follow', { followed: true })).status, 404);
  assert.equal((await call('PUT', '/api/doctors/dr_marcus_vance/follow', { followed: 'yes' })).status, 400);
  assert.equal((await call('PUT', '/api/medications/med_metoprolol_pm', { isTaken: true })).json.isTaken, true);
  assert.equal((await call('PUT', '/api/activities/act_bp_check', { isCompleted: true })).json.isCompleted, true);
}));

test('profile update validates plan tier', () => withServer({}, async (call) => {
  const p = (await call('GET', '/api/profile')).json;
  assert.equal((await call('PUT', '/api/profile', { ...p, planTier: 'CORE' })).json.planTier, 'CORE');
  assert.equal((await call('PUT', '/api/profile', { ...p, planTier: 'GOLD' })).status, 400);
}));

test('triage mirrors the app rules', () => withServer({}, async (call) => {
  const cardiac = (await call('POST', '/api/triage/assess', { query: 'Suspected heart pain / chest tightness' })).json;
  assert.equal(cardiac.isRedFlag, true);
  assert.equal(cardiac.rankedHospitalIds[0], 'st_jude');
  const ankle = (await call('POST', '/api/triage/assess', { query: 'Severe ankle fracture' })).json;
  assert.equal(ankle.detectedSpecialty, 'Orthopedics');
  assert.equal(ankle.rankedHospitalIds[0], 'apex_ortho');
  const fever = (await call('POST', '/api/triage/assess', { query: 'High fever & dehydration' })).json;
  assert.equal(fever.rankedHospitalIds[0], 'citywest_clinic');
  assert.equal((await call('POST', '/api/triage/assess', { query: '  ' })).status, 400);
}));

test('triage uses a valid UnoRouter response', () => withServer({
  unoRouter: { assess: async () => ({
    query: 'mild cough', urgency: 'STANDARD_CARE', isRedFlag: false,
    redFlagHeadline: null, redFlagGuidance: null, detectedSpecialty: 'General Medicine',
    requiredEquipment: ['Urgent Care'], clinicalSummary: 'Seek professional evaluation for symptom intake.',
    rankedHospitalIds: ['citywest_clinic'], matchReasons: { citywest_clinic: 'Urgent care available' },
    isSimulatedFallback: false,
  }) },
}, async (call) => {
  const result = await call('POST', '/api/triage/assess', { query: 'mild cough' });
  assert.equal(result.status, 200);
  assert.equal(result.json.isSimulatedFallback, false);
  assert.equal(result.json.detectedSpecialty, 'General Medicine');
}));

test('triage falls back when UnoRouter is unavailable, times out, returns invalid data, or errors', async () => {
  const fallbackCases = [
    { name: 'unavailable', assess: async () => null },
    { name: 'timeout', assess: async () => null },
    { name: 'invalid', assess: async () => null },
    { name: 'api error', assess: async () => { throw new Error('provider failure'); } },
  ];
  for (const fallback of fallbackCases) {
    await withServer({ unoRouter: fallback }, async (call) => {
      const result = await call('POST', '/api/triage/assess', { query: 'High fever & dehydration' });
      assert.equal(result.status, 200, fallback.name);
      assert.equal(result.json.rankedHospitalIds[0], 'citywest_clinic', fallback.name);
    });
  }
});

test('triage keeps local emergency red flags ahead of UnoRouter', () => withServer({
  unoRouter: { assess: async () => { throw new Error('must not be called'); } },
}, async (call) => {
  const result = await call('POST', '/api/triage/assess', { query: 'chest pain' });
  assert.equal(result.status, 200);
  assert.equal(result.json.isRedFlag, true);
  assert.equal(result.json.urgency, 'EMERGENCY_RED_FLAG');
}));

test('triage logging identifies priority and fallback without sensitive data', () => {
  const messages = [];
  const logger = {
    info: (message) => messages.push(message),
    warn: (message) => messages.push(message),
  };
  return withServer({ logger, unoRouter: { assess: async () => null } }, async (call) => {
    await call('POST', '/api/triage/assess', { query: 'mild fever' });
    await call('POST', '/api/triage/assess', { query: 'chest pain' });
    assert.ok(messages.some((message) => message.includes('local fallback returned')));
    assert.ok(messages.some((message) => message.includes('local emergency screening priority')));
    assert.ok(messages.every((message) => !message.includes('mild fever') && !message.includes('chest pain')));
    assert.ok(messages.every((message) => !message.includes('Authorization') && !message.includes('Bearer')));
  });
});

test('UnoRouter client safely falls back when key or model is missing', async () => {
  let called = false;
  const client = createUnoRouterClient({
    env: { UNOROUTER_BASE_URL: 'https://api.unorouter.com/v1' },
    fetchImpl: async () => { called = true; },
  });
  assert.equal(await client.assess('fever', []), null);
  assert.equal(called, false);
});

test('UnoRouter client rejects invalid responses, API errors, and timeouts', async () => {
  const baseEnv = {
    UNOROUTER_API_KEY: 'test-only-key',
    UNOROUTER_MODEL: 'test-model',
    UNOROUTER_TIMEOUT_MS: '10',
  };
  const invalid = createUnoRouterClient({
    env: baseEnv,
    fetchImpl: async () => ({ ok: true, json: async () => ({ choices: [{ message: { content: '{"invalid":true}' } }] }) }),
  });
  assert.equal(await invalid.assess('fever', []), null);

  const apiError = createUnoRouterClient({ env: baseEnv, fetchImpl: async () => ({ ok: false, status: 500, json: async () => ({}) }) });
  assert.equal(await apiError.assess('fever', []), null);

  const timeout = createUnoRouterClient({
    env: baseEnv,
    fetchImpl: async (_url, options) => new Promise((_resolve, reject) => {
      options.signal.addEventListener('abort', () => reject(new Error('aborted')));
    }),
  });
  assert.equal(await timeout.assess('fever', []), null);
});

test('UnoRouter client preserves provider error details and Retry-After for 429', async () => {
  const result = await require('./unorouter').requestUnoRouter({
    env: { UNOROUTER_API_KEY: 'test-only-key', UNOROUTER_MODEL: 'gpt-oss-120b:free' },
    hospitals: [],
    query: 'fever',
    fetchImpl: async () => ({
      ok: false,
      status: 429,
      headers: { get: (name) => name === 'Retry-After' ? '38' : null },
      json: async () => ({ error: { code: 'free_model_rate_limit', message: 'try again later' } }),
    }),
    logger: null,
  });
  assert.equal(result.authenticationSucceeded, true);
  assert.equal(result.modelResponded, false);
  assert.match(result.reason, /HTTP 429/);
  assert.match(result.reason, /free_model_rate_limit/);
  assert.match(result.reason, /retry after 38s/);
});

test('UnoRouter client accepts JSON returned as content parts', async () => {
  const response = {
    urgency: 'STANDARD_CARE', isRedFlag: false, redFlagHeadline: null, redFlagGuidance: null,
    detectedSpecialty: 'General Medicine', requiredEquipment: ['Urgent Care'],
    clinicalSummary: 'Seek professional evaluation for symptom intake.',
    rankedHospitalIds: [], matchReasons: {},
  };
  const result = await require('./unorouter').requestUnoRouter({
    env: { UNOROUTER_API_KEY: 'test-only-key', UNOROUTER_MODEL: 'gpt-oss-120b:free' },
    hospitals: [], query: 'fever', logger: null,
    fetchImpl: async () => ({ ok: true, status: 200, json: async () => ({ choices: [{ message: { content: [{ type: 'text', text: JSON.stringify(response) }] } }] }) }),
  });
  assert.equal(result.status, 'success');
  assert.equal(result.assessment.isSimulatedFallback, false);
});

function validModelAssessment(overrides = {}) {
  return {
    query: 'mild cough',
    urgency: 'STANDARD_CARE',
    isRedFlag: false,
    redFlagHeadline: null,
    redFlagGuidance: null,
    detectedSpecialty: 'General Medicine',
    requiredEquipment: ['Urgent Care'],
    clinicalSummary: 'Seek professional evaluation for symptom intake.',
    rankedHospitalIds: [],
    matchReasons: {},
    isSimulatedFallback: false,
    ...overrides,
  };
}

function mockedUnoResponse(content) {
  return { ok: true, status: 200, json: async () => ({ choices: [{ message: { content } }] }) };
}

test('UnoRouter client accepts valid plain JSON and sends the exact schema instructions', async () => {
  let request;
  const result = await require('./unorouter').requestUnoRouter({
    env: { UNOROUTER_API_KEY: 'test-only-key', UNOROUTER_MODEL: 'test-model' },
    hospitals: [], query: 'mild cough', logger: null,
    fetchImpl: async (_url, options) => { request = JSON.parse(options.body); return mockedUnoResponse(JSON.stringify(validModelAssessment())); },
  });
  assert.equal(result.status, 'success');
  assert.equal(result.assessment.query, 'mild cough');
  assert.match(request.messages[0].content, /existing TriageAssessment schema exactly/);
  assert.match(request.messages[0].content, /isSimulatedFallback/);
});

test('UnoRouter client extracts fenced JSON with surrounding prose', async () => {
  const content = 'Here is the assessment:\n```json\n' + JSON.stringify(validModelAssessment()) + '\n```\n';
  const result = await require('./unorouter').requestUnoRouter({
    env: { UNOROUTER_API_KEY: 'test-only-key', UNOROUTER_MODEL: 'test-model' },
    hospitals: [], query: 'mild cough', logger: null,
    fetchImpl: async () => mockedUnoResponse(content),
  });
  assert.equal(result.status, 'success');
  assert.equal(result.assessment.urgency, 'STANDARD_CARE');
});

test('UnoRouter client rejects malformed JSON and missing schema fields', async () => {
  const env = { UNOROUTER_API_KEY: 'test-only-key', UNOROUTER_MODEL: 'test-model' };
  const malformed = await require('./unorouter').requestUnoRouter({
    env, hospitals: [], query: 'mild cough', logger: null,
    fetchImpl: async () => mockedUnoResponse('```json\n{"urgency":\n```'),
  });
  assert.equal(malformed.status, 'invalid_response');
  const missing = await require('./unorouter').requestUnoRouter({
    env, hospitals: [], query: 'mild cough', logger: null,
    fetchImpl: async () => mockedUnoResponse(JSON.stringify({ urgency: 'STANDARD_CARE', isRedFlag: false })),
  });
  assert.equal(missing.status, 'invalid_response');
  assert.equal(missing.assessment, null);
});

test('server returns local fallback when AI JSON is malformed or incomplete', () => withServer({
  unoRouter: { assess: async () => null },
}, async (call) => {
  const result = await call('POST', '/api/triage/assess', { query: 'mild cough' });
  assert.equal(result.status, 200);
  assert.equal(result.json.urgency, 'STANDARD_CARE');
  assert.equal(result.json.detectedSpecialty, 'General Medicine');
}));

test('pre-arrival alert progresses over time', () => withServer({ alertTimings: { acknowledgedMs: 30, bayAssignedMs: 80 } }, async (call) => {
  const created = await call('POST', '/api/pre-arrival-alerts', { hospitalId: 'st_jude', doctorId: 'dr_priya_nair' });
  assert.equal(created.status, 201);
  assert.equal(created.json.stage, 'SENT');
  await new Promise((r) => setTimeout(r, 120));
  const later = (await call('GET', `/api/pre-arrival-alerts/${created.json.id}`)).json;
  assert.equal(later.stage, 'BAY_ASSIGNED');
  assert.equal(later.bay, 'ER Bay 4');
  assert.equal((await call('POST', '/api/pre-arrival-alerts', { hospitalId: 'nope' })).status, 400);
}));

test('consultation upload is idempotent', () => withServer({}, async (call, store) => {
  const summary = {
    doctorName: 'Dr. Priya Nair', specialty: 'Interventional Cardiologist', hospitalName: 'St. Jude', durationFormatted: '01:05',
    feeUsd: 60, clinicalNotes: 'n', ePrescriptionItems: ['a'], followUpAdvice: 'f', isPriorityConnect: false,
  };
  const body = { doctorId: 'dr_priya_nair', durationSeconds: 65, summary };
  assert.equal((await call('PUT', '/api/consultations/abc-123', body)).status, 201);
  assert.equal((await call('PUT', '/api/consultations/abc-123', body)).status, 200);
  assert.equal(store.data.consultations.length, 1);
  assert.equal((await call('GET', '/api/consultations')).json.length, 1);
  assert.equal((await call('PUT', '/api/consultations/x', { doctorId: 'd' })).status, 400);
}));

test('bearer token is enforced when configured; health stays open', () => withServer({ token: 's3cret' }, async (call) => {
  assert.equal((await call('GET', '/api/health')).status, 200);
  assert.equal((await call('GET', '/api/hospitals')).status, 401);
  assert.equal((await call('GET', '/api/hospitals', undefined, { Authorization: 'Bearer s3cret' })).status, 200);
}));

test('unknown route 404, wrong method 405, bad JSON 400', () => withServer({}, async (call, _store, base) => {
  assert.equal((await call('GET', '/api/nope')).status, 404);
  assert.equal((await call('DELETE', '/api/hospitals')).status, 405);
  const bad = await fetch(`${base}/api/triage/assess`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: '{not json' });
  assert.equal(bad.status, 400);
}));
