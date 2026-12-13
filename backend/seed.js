'use strict';
// Seed data. Field names intentionally match the Kotlin models in
// app/src/main/java/com/example/model/CareModels.kt (Moshi reads them verbatim).

const hospital = (id, name, shortName, distanceKm, etaMinutes, rating, reviewCount, specialtyTags, equipmentTags,
  facilities, c, address, trafficSummary, routeSteps, is24x7Emergency) => ({
  id, name, shortName, distanceKm, etaMinutes, rating, reviewCount, specialtyTags, equipmentTags,
  facilities: facilities.map(([name, statusText, tone]) => ({ name, statusText, tone })),
  costBreakdown: {
    facilityFeeMin: c[0], facilityFeeMax: c[1], consultationMin: c[2], consultationMax: c[3],
    diagnosticsMin: c[4], diagnosticsMax: c[5], treatmentMin: c[6], treatmentMax: c[7],
  },
  address, trafficSummary,
  routeSteps: routeSteps.map(([instruction, distanceLabel]) => ({ instruction, distanceLabel })),
  is24x7Emergency,
});

const doctor = (id, name, specialty, specialtyCategory, hospitalId, hospitalName, experienceYears, dutyLabel,
  dutyState, visitCount, isFollowed, consultFeeUsd, credentials, nextAvailableNote) => ({
  id, name, specialty, specialtyCategory, hospitalId, hospitalName, experienceYears, dutyLabel, dutyState,
  visitCount, isFollowed, consultFeeUsd, credentials, nextAvailableNote,
});

const hospitals = [
  hospital('st_jude', 'St. Jude Heart & Vascular Institute', 'St. Jude Heart', 1.8, 6, 4.9, 1280,
    ['Cardiology', 'Cardiac Surgery', 'Emergency Medicine'],
    ['Cath Lab', 'Cardiac ICU', '24/7 Emergency', 'ECG & Troponin'],
    [['Cath Lab', 'Available', 'AVAILABLE'], ['Cardiac ICU', '3 Beds Open', 'AVAILABLE'], ['24/7 Emergency', 'Available', 'AVAILABLE']],
    [350, 650, 150, 280, 280, 620, 420, 1250],
    '410 Meridian Cardiac Plaza, Sector 14', 'Clear route via Central Boulevard (light traffic)',
    [['Head north on Sector 18 Main Ave toward Metro Hub', '0.4 km'], ['Turn right onto Central Boulevard (express lane)', '1.1 km'], ['Arrive at St. Jude Emergency Bay Entrance', '0.3 km']],
    true),
  hospital('metro_general', 'Metro General Multispecialty Hospital', 'Metro General', 3.4, 11, 4.7, 2410,
    ['Internal Medicine', 'Neurology', 'Cardiology', 'Trauma'],
    ['Trauma Center', 'MRI/CT', 'Cath Lab', 'ICU'],
    [['Trauma Center', 'Available', 'AVAILABLE'], ['MRI/CT', 'Available', 'AVAILABLE'], ['Cath Lab', 'Busy - 45m wait', 'BUSY']],
    [260, 490, 110, 220, 230, 510, 250, 680],
    '88 Civic Center Parkway, Downtown', 'Moderate flow near Civic Underpass (+2 min)',
    [['Take Sector 18 South Ramp onto Civic Parkway', '1.6 km'], ['Continue straight past Metro Station Square', '1.3 km'], ['Enter Metro General Ambulance & ER Gate B', '0.5 km']],
    true),
  hospital('apex_ortho', 'Apex Ortho & Neuro Care', 'Apex Ortho & Neuro', 4.9, 15, 4.8, 960,
    ['Orthopedics', 'Neurology', 'Trauma Surgery'],
    ['Orthopedic Surgery', '3T MRI', 'Digital X-Ray'],
    [['Orthopedic Surgery', 'Available', 'AVAILABLE'], ['3T MRI', 'Available', 'AVAILABLE'], ['Cath Lab', 'Not Available', 'UNAVAILABLE']],
    [220, 410, 120, 240, 180, 450, 180, 500],
    '190 Westcrest Spine & Joint Way', 'Steady traffic along Westcrest Arterial',
    [['Exit Sector 18 West toward Arterial Ring Road', '2.0 km'], ['Merge onto Westcrest Arterial for 2.4 km', '2.4 km'], ['Turn left into Apex Trauma & Ortho Drop-off', '0.5 km']],
    true),
  hospital('citywest_clinic', 'CityWest Community Clinic', 'CityWest Clinic', 1.1, 4, 4.5, 615,
    ['General Medicine', 'Urgent Care', 'Primary Care'],
    ['Urgent Care', 'Basic X-Ray', 'IV Hydration'],
    [['Urgent Care', 'Available', 'AVAILABLE'], ['Basic X-Ray', 'Available', 'AVAILABLE'], ['ICU', 'Not Available', 'UNAVAILABLE']],
    [55, 120, 35, 80, 30, 100, 30, 100],
    '24 Maple Street, CityWest', 'Clear local streets (4 mins)',
    [['Walk or drive west on Sector 18 Crossroad', '0.6 km'], ['Turn right onto Maple Street', '0.5 km']],
    false),
];

const doctors = [
  doctor('dr_priya_nair', 'Dr. Priya Nair', 'Interventional Cardiologist', 'Cardiology', 'st_jude', 'St. Jude Heart & Vascular Institute', 14, 'On Duty - Available Now', 'AVAILABLE_NOW', 4, true, 60, 'MD, DM Cardiology, FACC', 'Ready for immediate ER & tele-consult'),
  doctor('dr_marcus_vance', 'Dr. Marcus Vance', 'Emergency Cardiac Surgeon', 'Cardiology', 'st_jude', 'St. Jude Heart & Vascular Institute', 17, 'On Duty - Cath Bay 2', 'ON_DUTY', 0, false, 85, 'MD, FACS Cardiothoracic', 'On emergency standby for acute cardiac admissions'),
  doctor('dr_elena_rostova', 'Dr. Elena Rostova', 'Internal Medicine & Primary Care', 'General Medicine', 'metro_general', 'Metro General Multispecialty Hospital', 11, 'On Duty - Available Now', 'AVAILABLE_NOW', 7, true, 40, 'MD, FACP Internal Medicine', 'Immediate urgent fever, infection & hypertension consults'),
  doctor('dr_kenji_takahashi', 'Dr. Kenji Takahashi', 'Orthopedic Trauma Surgeon', 'Orthopedics', 'apex_ortho', 'Apex Ortho & Neuro Care', 13, 'In Surgery - Free in 15m', 'AVAILABLE_SOON', 2, false, 65, 'MS Ortho, AO Trauma Fellow', 'Trauma OR wrap-up in 15 mins; X-ray pre-order ready'),
  doctor('dr_sarah_jenkins', 'Dr. Sarah Jenkins', 'Neurologist', 'Neurology', 'metro_general', 'Metro General Multispecialty Hospital', 12, 'On Duty - Available Now', 'AVAILABLE_NOW', 0, true, 70, 'MD, FAAN Vascular Neurology', 'Stroke & acute migraine unit active'),
  doctor('dr_arjun_mehta', 'Dr. Arjun Mehta', 'General Physician', 'General Medicine', 'citywest_clinic', 'CityWest Community Clinic', 8, 'On Duty - Available Now', 'AVAILABLE_NOW', 1, false, 25, 'MBBS, MRCGP Family Medicine', 'Walk-in & rapid urgent care slots open'),
];

const med = (id, name, dosage, timeSlot, scheduledTime, mealRule, isTaken) =>
  ({ id, name, dosage, timeSlot, scheduledTime, mealRule, isTaken });
const instr = (id, category, title, details, restrictionNote) => ({
  id, category, title, details, restrictionNote, prescribedBy: 'Dr. Priya Nair', prescribedDate: '5 days ago',
});

const recoveryPlan = {
  conditionTitle: 'Post-Angioplasty & Hypertension Management',
  dischargeSummary: 'Clinician-approved post-catheterization recovery protocol. Follow daily medication timing strictly and report any chest tightness or access-site swelling immediately.',
  prescribedBy: 'Dr. Priya Nair',
  dischargeDateLabel: 'Discharged 5 days ago',
  medications: [
    med('med_clopidogrel', 'Clopidogrel 75mg', '1 tablet', 'MORNING', '8:00 AM', 'With breakfast', true),
    med('med_metoprolol_am', 'Metoprolol 25mg', '1 tablet', 'MORNING', '8:00 AM', 'With breakfast', true),
    med('med_metoprolol_pm', 'Metoprolol 25mg', '1 tablet', 'NIGHT', '8:00 PM', 'After evening meal', false),
    med('med_atorvastatin', 'Atorvastatin 20mg', '1 tablet', 'NIGHT', '9:00 PM', 'After dinner', false),
  ],
  instructions: [
    instr('inst_lifting', 'Post-Op Precaution', 'Activity & Lifting Restriction',
      'Keep radial/femoral puncture site clean and dry. Avoid pushing, pulling, or heavy lifting while arterial healing completes.',
      'No lifting > 5 kg or steep stairs for 2 weeks'),
    instr('inst_diet', 'Clinician Diet Plan', 'Low-Sodium DASH Heart Diet',
      'Prioritize leafy greens, whole grains, lean poultry/fish, and potassium-rich fruits. Avoid processed snacks and canned soups.',
      'Strict sodium cap: < 1,500 mg/day'),
    instr('inst_activity', 'Physical Activity Plan', 'Graduated Flat-Surface Walking',
      'Perform calm, conversational-pace walks on level indoor or park paths. Stop immediately if dizziness or chest pressure occurs.',
      '15-minute slow flat-surface walk twice daily'),
  ],
  dietRules: [
    'Low-sodium DASH diet (<1,500 mg sodium/day)',
    'Hydrate evenly (1.5L–2.0L water unless otherwise directed)',
    'Zero added table salt or high-sodium sauces',
  ],
  activityChecklist: [
    { id: 'act_walk_am', title: 'Morning 15-min flat-surface walk', subtitle: 'Slow steady pace; monitor breathing comfort', isCompleted: true },
    { id: 'act_bp_check', title: 'Log resting blood pressure & pulse', subtitle: 'Sit quietly 5 mins prior to cuff reading', isCompleted: false },
    { id: 'act_walk_pm', title: 'Evening 15-min flat-surface walk', subtitle: 'Avoid hills, steep stairs, or lifting > 5 kg', isCompleted: false },
  ],
};

const userProfile = {
  name: 'Alex Rivera',
  age: 42,
  location: 'Sector 18 / Downtown Metro',
  planTier: 'PLUS',
  personalizationConsent: true,
};

function createSeed() {
  return JSON.parse(JSON.stringify({
    hospitals, doctors, recoveryPlan, userProfile,
    consultations: [],
    preArrivalAlerts: [],
  }));
}

module.exports = { createSeed };
