'use strict';

const DEFAULT_BASE_URL = 'https://api.unorouter.com/v1';
const DEFAULT_TIMEOUT_MS = 8_000;
const DEFAULT_MODEL = 'gpt-oss-120b:free';
const VALID_URGENCY = new Set(['EMERGENCY_RED_FLAG', 'URGENT_SPECIALTY', 'STANDARD_CARE']);

const asNonEmptyString = (value) => typeof value === 'string' && value.trim().length > 0;

function logSafe(logger, level, message) {
  if (logger && typeof logger[level] === 'function') logger[level](message);
}

function readConfig(env) {
  const missing = [];
  if (!asNonEmptyString(env.UNOROUTER_API_KEY)) missing.push('UNOROUTER_API_KEY');
  if (!asNonEmptyString(env.UNOROUTER_MODEL)) missing.push('UNOROUTER_MODEL');
  return { missing };
}

function parseMessageContent(content) {
  if (content && typeof content === 'object' && !Array.isArray(content)) return content;
  const text = Array.isArray(content)
    ? content.filter((part) => part && typeof part.text === 'string').map((part) => part.text).join('')
    : content;
  if (typeof text !== 'string') return null;
  const trimmed = text.trim();
  const fenced = trimmed.match(/```(?:json)?\s*([\s\S]*?)\s*```/i);
  const candidate = fenced ? fenced[1].trim() : trimmed;
  const start = candidate.indexOf('{');
  const end = candidate.lastIndexOf('}');
  const jsonText = start >= 0 && end > start ? candidate.slice(start, end + 1) : candidate;
  try {
    const parsed = JSON.parse(jsonText);
    return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : null;
  } catch {
    return null;
  }
}

async function readProviderError(response) {
  try {
    const payload = await response.json();
    const error = payload?.error;
    if (typeof error === 'string') return error;
    if (error && typeof error === 'object') return [error.code, error.message].filter(asNonEmptyString).join(': ');
    return null;
  } catch {
    return null;
  }
}

function headerValue(headers, name) {
  return headers && typeof headers.get === 'function' ? (headers.get(name) || headers.get(name.toLowerCase()) || null) : null;
}

function containsUnsafeAdvice(value) {
  return /\b(diagnosed|prescription|prescribed|dosage|take\s+\d|\d+\s*mg)\b/i.test(value);
}

function normalizeAssessment(raw, query, hospitals) {
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)
    || !VALID_URGENCY.has(raw.urgency) || typeof raw.isRedFlag !== 'boolean') return null;
  if (raw.query != null && (!asNonEmptyString(raw.query) || raw.query.trim() !== query.trim())) return null;
  if (raw.isSimulatedFallback != null && raw.isSimulatedFallback !== false) return null;
  if (!asNonEmptyString(raw.detectedSpecialty) || !Array.isArray(raw.requiredEquipment)
    || !raw.requiredEquipment.every(asNonEmptyString) || !asNonEmptyString(raw.clinicalSummary)) return null;
  if (containsUnsafeAdvice(raw.clinicalSummary)) return null;

  const isEmergency = raw.urgency === 'EMERGENCY_RED_FLAG';
  if (raw.isRedFlag !== isEmergency) return null;
  if (isEmergency) {
    if (!asNonEmptyString(raw.redFlagHeadline) || !asNonEmptyString(raw.redFlagGuidance)
      || !/call|emergency|911|112/i.test(`${raw.redFlagHeadline} ${raw.redFlagGuidance}`)) return null;
    if (containsUnsafeAdvice(`${raw.redFlagHeadline} ${raw.redFlagGuidance}`)) return null;
  } else if (raw.redFlagHeadline != null || raw.redFlagGuidance != null) {
    return null;
  }

  const hospitalIds = new Set(hospitals.map((hospital) => hospital.id));
  if (!Array.isArray(raw.rankedHospitalIds) || !raw.rankedHospitalIds.every((id) => hospitalIds.has(id))) return null;
  if (!raw.matchReasons || typeof raw.matchReasons !== 'object' || Array.isArray(raw.matchReasons)
    || Object.entries(raw.matchReasons).some(([id, reason]) => !hospitalIds.has(id) || !asNonEmptyString(reason)
      || containsUnsafeAdvice(reason))) return null;

  return {
    query,
    urgency: raw.urgency,
    isRedFlag: raw.isRedFlag,
    redFlagHeadline: isEmergency ? raw.redFlagHeadline.trim() : null,
    redFlagGuidance: isEmergency ? raw.redFlagGuidance.trim() : null,
    detectedSpecialty: raw.detectedSpecialty.trim(),
    requiredEquipment: raw.requiredEquipment.map((item) => item.trim()),
    clinicalSummary: raw.clinicalSummary.trim(),
    rankedHospitalIds: raw.rankedHospitalIds,
    matchReasons: raw.matchReasons,
    isSimulatedFallback: false,
  };
}

async function requestUnoRouter({ env = process.env, fetchImpl = globalThis.fetch, query, hospitals, logger = console }) {
  const { missing } = readConfig(env);
  if (missing.length > 0) {
    const reason = `missing configuration: ${missing.join(', ')}`;
    logSafe(logger, 'warn', `[unorouter] ${reason}; local fallback will be used`);
    return { assessment: null, status: 'missing_configuration', reason, authenticationSucceeded: false, modelResponded: false };
  }
  if (typeof fetchImpl !== 'function') {
    const reason = 'fetch is unavailable in this Node.js runtime';
    logSafe(logger, 'warn', `[unorouter] ${reason}; local fallback will be used`);
    return { assessment: null, status: 'runtime_error', reason, authenticationSucceeded: null, modelResponded: false };
  }

  const apiKey = env.UNOROUTER_API_KEY;
  const model = env.UNOROUTER_MODEL || DEFAULT_MODEL;
  const baseUrl = (env.UNOROUTER_BASE_URL || DEFAULT_BASE_URL).replace(/\/+$/, '');
  const parsedTimeout = Number(env.UNOROUTER_TIMEOUT_MS || DEFAULT_TIMEOUT_MS);
  const timeoutMs = Number.isFinite(parsedTimeout) && parsedTimeout > 0 ? parsedTimeout : DEFAULT_TIMEOUT_MS;
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), timeoutMs);

  const systemPrompt = [
    'You are a cautious symptom-triage assistant, not a doctor.',
    'Do not diagnose conditions and do not recommend medications, dosages, or prescriptions.',
    'Return exactly one valid JSON object and no prose, Markdown, or code fences.',
    'The JSON must match the existing TriageAssessment schema exactly with these fields and types:',
    'query (string echoing the user query), urgency (one of EMERGENCY_RED_FLAG, URGENT_SPECIALTY, STANDARD_CARE),',
    'isRedFlag (boolean), redFlagHeadline (string or null), redFlagGuidance (string or null),',
    'detectedSpecialty (string), requiredEquipment (string array), clinicalSummary (string),',
    'rankedHospitalIds (string array), matchReasons (object mapping hospital ID to string),',
    'isSimulatedFallback (boolean, always false).',
    'The backend will reject missing fields, wrong types, unknown hospital IDs, unsafe medical advice, or inconsistent red-flag fields.',
    'Use only the supplied hospital IDs. For red flags, clearly tell the user to call local emergency services.',
    'If uncertain, use STANDARD_CARE and recommend professional evaluation without diagnosing.',
    `Hospitals: ${JSON.stringify(hospitals.map(({ id, name, specialtyTags, equipmentTags }) => ({ id, name, specialtyTags, equipmentTags })))}`,
  ].join(' ');

  try {
    const response = await fetchImpl(`${baseUrl}/chat/completions`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${apiKey}` },
      body: JSON.stringify({
        model,
        messages: [
          { role: 'system', content: systemPrompt },
          { role: 'user', content: query },
        ],
        temperature: 0,
      }),
      signal: controller.signal,
    });
    // UnoRouter documents 403 as an authenticated key that is not allowed to use a model,
    // has no balance, or fails an IP allowlist; only 401 means authentication failed.
    const authenticationSucceeded = response.status !== 401;
    if (!response.ok) {
      const providerError = await readProviderError(response);
      const retryAfter = response.status === 429 ? headerValue(response.headers, 'Retry-After') : null;
      const details = providerError ? `: ${providerError}` : '';
      const retry = retryAfter ? `; retry after ${retryAfter}s` : '';
      const reason = `API failure (HTTP ${response.status ?? 'unknown'})${details}${retry}`;
      logSafe(logger, 'warn', `[unorouter] ${reason}; local fallback will be used`);
      return { assessment: null, status: 'api_error', reason, authenticationSucceeded, modelResponded: false };
    }

    let payload;
    try {
      payload = await response.json();
    } catch {
      const reason = 'invalid JSON response';
      logSafe(logger, 'warn', `[unorouter] ${reason}; local fallback will be used`);
      return { assessment: null, status: 'invalid_response', reason, authenticationSucceeded, modelResponded: false };
    }
    const raw = parseMessageContent(payload?.choices?.[0]?.message?.content);
    const assessment = normalizeAssessment(raw, query, hospitals);
    if (!assessment) {
      const reason = 'invalid triage response';
      logSafe(logger, 'warn', `[unorouter] ${reason}; local fallback will be used`);
      return { assessment: null, status: 'invalid_response', reason, authenticationSucceeded, modelResponded: true };
    }
    logSafe(logger, 'info', '[unorouter] successful response accepted for triage');
    return { assessment, status: 'success', reason: null, authenticationSucceeded: true, modelResponded: true };
  } catch (error) {
    const reason = controller.signal.aborted ? 'timeout' : 'network failure';
    logSafe(logger, 'warn', `[unorouter] ${reason}; local fallback will be used`);
    return { assessment: null, status: reason, reason, authenticationSucceeded: null, modelResponded: false };
  } finally {
    clearTimeout(timeout);
  }
}

function createUnoRouterClient({ env = process.env, fetchImpl = globalThis.fetch, logger = console } = {}) {
  return {
    async assess(query, hospitals) {
      const result = await requestUnoRouter({ env, fetchImpl, query, hospitals, logger });
      return result.assessment;
    },
  };
}

async function runSmokeTest({ env = process.env, fetchImpl = globalThis.fetch, hospitals, logger } = {}) {
  return requestUnoRouter({
    env,
    fetchImpl,
    hospitals,
    query: 'A fictional test request for general symptom triage; do not diagnose or prescribe.',
    logger,
  });
}

module.exports = { createUnoRouterClient, normalizeAssessment, requestUnoRouter, runSmokeTest };
