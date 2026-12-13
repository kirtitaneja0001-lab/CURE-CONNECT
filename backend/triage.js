'use strict';
// Rule-based triage, mirroring SampleAiTriageRepository in the Android app.
// Swap `assess` for a call to a real model (e.g. Gemini) on the server so API keys never ship in the APK.
// Safety rule kept from the app: never invent diagnoses or prescriptions.

const CARDIAC = ['chest pain', 'chest tightness', 'heart pain', 'heart attack', 'left arm', 'crushing chest', 'palpitations', 'angina'];
const OTHER_RED = ['shortness of breath', "can't breathe", 'difficulty breathing', 'stroke', 'face drooping', 'slurred speech',
  'arm weakness', 'heavy bleeding', 'unconscious', 'passed out', 'fainted'];
const ORTHO = ['fracture', 'ankle', 'bone', 'broken', 'sprain', 'ortho', 'knee', 'wrist'];
const GENERAL = ['fever', 'dehydration', 'flu', 'infection', 'cough', 'vomit', 'cold', 'general'];

const has = (text, words) => words.some((w) => text.includes(w));

function assess(query, hospitals) {
  const q = String(query || '').toLowerCase();
  const ids = new Set(hospitals.map((h) => h.id));
  const rank = (list) => list.filter((id) => ids.has(id));
  const base = {
    query, isRedFlag: false, redFlagHeadline: null, redFlagGuidance: null, isSimulatedFallback: false,
  };

  if (has(q, CARDIAC)) {
    return {
      ...base, urgency: 'EMERGENCY_RED_FLAG', isRedFlag: true,
      redFlagHeadline: 'IMMEDIATE EMERGENCY ALERT — CALL 911 / 112 NOW',
      redFlagGuidance: 'Chest pain or tightness can indicate an acute cardiac event. Call local emergency services (911 / 112) immediately. Do NOT drive yourself. While waiting, sit upright and stay calm.',
      detectedSpecialty: 'Cardiology',
      requiredEquipment: ['Cath Lab', 'Cardiac ICU', '24/7 Emergency'],
      clinicalSummary: 'Red-flag cardiac symptoms detected. Prioritizing nearby facilities with an immediately available Cath Lab and Cardiac ICU beds.',
      rankedHospitalIds: rank(['st_jude', 'metro_general', 'apex_ortho', 'citywest_clinic']),
      matchReasons: {
        st_jude: 'Best Match: Cath Lab Available + 3 Cardiac ICU Beds (6 mins)',
        metro_general: '24/7 Trauma & ICU, but Cath Lab has 45m wait',
        apex_ortho: 'No Cath Lab on site — not recommended for chest pain',
        citywest_clinic: 'Urgent Care only — no ICU or Cath Lab',
      },
    };
  }

  const neuroHeadache = q.includes('headache') && (q.includes('blurred') || q.includes('vision') || q.includes('sudden'));
  if (has(q, OTHER_RED) || neuroHeadache) {
    const isNeuro = q.includes('stroke') || q.includes('slurred') || q.includes('vision') || q.includes('headache');
    return {
      ...base, urgency: 'EMERGENCY_RED_FLAG', isRedFlag: true,
      redFlagHeadline: 'URGENT RED-FLAG ALERT — CALL 911 / 112 IMMEDIATELY',
      redFlagGuidance: 'Severe neurological, breathing, bleeding, or consciousness symptoms require immediate emergency medical evaluation. Call 911 / 112 right away rather than waiting.',
      detectedSpecialty: isNeuro ? 'Neurology' : 'Emergency Medicine',
      requiredEquipment: isNeuro ? ['MRI/CT', 'Trauma Center', '3T MRI'] : ['Trauma Center', '24/7 Emergency', 'ICU'],
      clinicalSummary: 'High-acuity red-flag symptoms flagged. Routing to facilities equipped with immediate CT/MRI neuroimaging and 24/7 trauma stabilization.',
      rankedHospitalIds: rank(['metro_general', 'apex_ortho', 'st_jude', 'citywest_clinic']),
      matchReasons: {
        metro_general: 'Best Match: MRI/CT + Trauma Center Available (11 mins)',
        apex_ortho: '3T MRI Available & Neuro care team (15 mins)',
        st_jude: '24/7 Emergency stabilization available (6 mins)',
        citywest_clinic: 'Clinic only — lacks CT/MRI & ICU support',
      },
    };
  }

  if (has(q, ORTHO)) {
    return {
      ...base, urgency: 'URGENT_SPECIALTY',
      detectedSpecialty: 'Orthopedics',
      requiredEquipment: ['Orthopedic Surgery', '3T MRI', 'Trauma Center'],
      clinicalSummary: 'Suspected musculoskeletal trauma. Prioritizing orthopedic surgical capability and high-resolution imaging. Keep the limb immobilized and elevated.',
      rankedHospitalIds: rank(['apex_ortho', 'metro_general', 'citywest_clinic', 'st_jude']),
      matchReasons: {
        apex_ortho: 'Top Specialty Match: Orthopedic Surgery & 3T MRI Available',
        metro_general: 'Trauma Center & CT imaging ready (11 mins)',
        citywest_clinic: 'Basic X-Ray only; limited for severe fractures',
        st_jude: 'Cardiac specialty center — not primary ortho facility',
      },
    };
  }

  if (has(q, GENERAL)) {
    return {
      ...base, urgency: 'STANDARD_CARE',
      detectedSpecialty: 'General Medicine',
      requiredEquipment: ['Urgent Care', 'IV Hydration', 'MRI/CT'],
      clinicalSummary: 'Acute febrile or dehydration symptoms mapped to Internal & Urgent Medicine. Nearest urgent clinic and multispecialty ER ranked by wait time and cost.',
      rankedHospitalIds: rank(['citywest_clinic', 'metro_general', 'st_jude', 'apex_ortho']),
      matchReasons: {
        citywest_clinic: 'Closest & Lowest Cost: Urgent Care Available (4 mins)',
        metro_general: 'Full Internal Medicine & inpatient labs (11 mins)',
        st_jude: '24/7 Emergency available if vitals worsen',
        apex_ortho: 'Specialty Ortho/Neuro focus',
      },
    };
  }

  return {
    ...base, urgency: 'STANDARD_CARE',
    detectedSpecialty: 'General Medicine',
    requiredEquipment: ['24/7 Emergency', 'Urgent Care', 'Diagnostics'],
    clinicalSummary: 'Symptom intake organized for clinical evaluation (no diagnosis generated). Matched nearby multispecialty and urgent care facilities by distance and availability.',
    rankedHospitalIds: rank(['metro_general', 'citywest_clinic', 'st_jude', 'apex_ortho']),
    matchReasons: {
      metro_general: 'Broadest Multispecialty & Diagnostic Coverage',
      citywest_clinic: 'Fastest Urgent Care access nearby (4 mins)',
      st_jude: '24/7 Emergency & Cardiac specialty',
      apex_ortho: 'Specialized Ortho & Neuro diagnostics',
    },
  };
}

module.exports = { assess };
