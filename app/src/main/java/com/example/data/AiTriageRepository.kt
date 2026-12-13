package com.example.data

import com.example.model.Hospital
import com.example.model.TriageAssessment
import com.example.model.TriageUrgency
import kotlinx.coroutines.delay

/**
 * Abstraction for CarePulse symptom triage and facility matching.
 * Currently backed by [SampleAiTriageRepository] when Firebase AI Logic is not enabled.
 */
interface AiTriageRepository {
  suspend fun assessSymptoms(
    query: String,
    hospitals: List<Hospital>,
  ): TriageAssessment
}

/**
 * Built-in intelligent clinical triage fallback engine.
 * Enforces immediate red-flag emergency screening, symptom-to-specialty/equipment mapping,
 * and strict anti-hallucination guardrails (never invents diagnoses or prescriptions).
 */
class SampleAiTriageRepository : AiTriageRepository {

  private val cardiacRedFlags =
    listOf(
      "chest pain",
      "chest tightness",
      "heart pain",
      "heart attack",
      "left arm",
      "crushing chest",
      "palpitations",
      "angina",
    )

  private val respiratoryOrStrokeRedFlags =
    listOf(
      "shortness of breath",
      "can't breathe",
      "difficulty breathing",
      "stroke",
      "face drooping",
      "slurred speech",
      "arm weakness",
      "heavy bleeding",
      "unconscious",
      "passed out",
      "fainted",
    )

  override suspend fun assessSymptoms(
    query: String,
    hospitals: List<Hospital>,
  ): TriageAssessment {
    // Simulate realistic streaming-triage latency
    delay(550)

    val lower = query.lowercase()

    val isCardiacRedFlag = cardiacRedFlags.any { it in lower }
    val isOtherRedFlag = respiratoryOrStrokeRedFlags.any { it in lower }
    val isRedFlag = isCardiacRedFlag || isOtherRedFlag

    return when {
      isCardiacRedFlag -> {
        val ranked = listOf("st_jude", "metro_general", "apex_ortho", "citywest_clinic")
        TriageAssessment(
          query = query,
          urgency = TriageUrgency.EMERGENCY_RED_FLAG,
          isRedFlag = true,
          redFlagHeadline = "IMMEDIATE EMERGENCY ALERT — CALL 911 / 112 NOW",
          redFlagGuidance =
            "Chest pain or tightness can indicate an acute cardiac event. Call local emergency services (911 / 112) immediately. Do NOT drive yourself. While waiting, sit upright and stay calm.",
          detectedSpecialty = "Cardiology",
          requiredEquipment = listOf("Cath Lab", "Cardiac ICU", "24/7 Emergency"),
          clinicalSummary =
            "Red-flag cardiac symptoms detected. Prioritizing nearby facilities with an immediately available Cath Lab and Cardiac ICU beds.",
          rankedHospitalIds = ranked.filter { id -> hospitals.any { it.id == id } },
          matchReasons =
            mapOf(
              "st_jude" to "Best Match: Cath Lab Available + 3 Cardiac ICU Beds (6 mins)",
              "metro_general" to "24/7 Trauma & ICU, but Cath Lab has 45m wait",
              "apex_ortho" to "No Cath Lab on site — not recommended for chest pain",
              "citywest_clinic" to "Urgent Care only — no ICU or Cath Lab",
            ),
          isSimulatedFallback = true,
        )
      }

      isOtherRedFlag || ("headache" in lower && ("blurred" in lower || "vision" in lower || "sudden" in lower)) -> {
        val isNeuro = "stroke" in lower || "slurred" in lower || "vision" in lower || "headache" in lower
        val specialty = if (isNeuro) "Neurology" else "Emergency Medicine"
        val equipment =
          if (isNeuro) listOf("MRI/CT", "Trauma Center", "3T MRI")
          else listOf("Trauma Center", "24/7 Emergency", "ICU")
        val ranked = listOf("metro_general", "apex_ortho", "st_jude", "citywest_clinic")
        TriageAssessment(
          query = query,
          urgency = TriageUrgency.EMERGENCY_RED_FLAG,
          isRedFlag = true,
          redFlagHeadline = "URGENT RED-FLAG ALERT — CALL 911 / 112 IMMEDIATELY",
          redFlagGuidance =
            "Severe neurological, breathing, bleeding, or consciousness symptoms require immediate emergency medical evaluation. Call 911 / 112 right away rather than waiting.",
          detectedSpecialty = specialty,
          requiredEquipment = equipment,
          clinicalSummary =
            "High-acuity red-flag symptoms flagged. Routing to facilities equipped with immediate CT/MRI neuroimaging and 24/7 trauma stabilization.",
          rankedHospitalIds = ranked.filter { id -> hospitals.any { it.id == id } },
          matchReasons =
            mapOf(
              "metro_general" to "Best Match: MRI/CT + Trauma Center Available (11 mins)",
              "apex_ortho" to "3T MRI Available & Neuro care team (15 mins)",
              "st_jude" to "24/7 Emergency stabilization available (6 mins)",
              "citywest_clinic" to "Clinic only — lacks CT/MRI & ICU support",
            ),
          isSimulatedFallback = true,
        )
      }

      listOf("fracture", "ankle", "bone", "broken", "sprain", "ortho", "knee", "wrist")
        .any { it in lower } -> {
        val ranked = listOf("apex_ortho", "metro_general", "citywest_clinic", "st_jude")
        TriageAssessment(
          query = query,
          urgency = TriageUrgency.URGENT_SPECIALTY,
          isRedFlag = false,
          redFlagHeadline = null,
          redFlagGuidance = null,
          detectedSpecialty = "Orthopedics",
          requiredEquipment = listOf("Orthopedic Surgery", "3T MRI", "Trauma Center"),
          clinicalSummary =
            "Suspected musculoskeletal trauma. Prioritizing orthopedic surgical capability and high-resolution imaging. Keep the limb immobilized and elevated.",
          rankedHospitalIds = ranked.filter { id -> hospitals.any { it.id == id } },
          matchReasons =
            mapOf(
              "apex_ortho" to "Top Specialty Match: Orthopedic Surgery & 3T MRI Available",
              "metro_general" to "Trauma Center & CT imaging ready (11 mins)",
              "citywest_clinic" to "Basic X-Ray only; limited for severe fractures",
              "st_jude" to "Cardiac specialty center — not primary ortho facility",
            ),
          isSimulatedFallback = true,
        )
      }

      listOf("fever", "dehydration", "flu", "infection", "cough", "vomit", "cold", "general")
        .any { it in lower } -> {
        val ranked = listOf("citywest_clinic", "metro_general", "st_jude", "apex_ortho")
        TriageAssessment(
          query = query,
          urgency = TriageUrgency.STANDARD_CARE,
          isRedFlag = false,
          redFlagHeadline = null,
          redFlagGuidance = null,
          detectedSpecialty = "General Medicine",
          requiredEquipment = listOf("Urgent Care", "IV Hydration", "MRI/CT"),
          clinicalSummary =
            "Acute febrile or dehydration symptoms mapped to Internal & Urgent Medicine. Nearest urgent clinic and multispecialty ER ranked by wait time and cost.",
          rankedHospitalIds = ranked.filter { id -> hospitals.any { it.id == id } },
          matchReasons =
            mapOf(
              "citywest_clinic" to "Closest & Lowest Cost: Urgent Care Available (4 mins)",
              "metro_general" to "Full Internal Medicine & inpatient labs (11 mins)",
              "st_jude" to "24/7 Emergency available if vitals worsen",
              "apex_ortho" to "Specialty Ortho/Neuro focus",
            ),
          isSimulatedFallback = true,
        )
      }

      else -> {
        val ranked = listOf("metro_general", "citywest_clinic", "st_jude", "apex_ortho")
        TriageAssessment(
          query = query,
          urgency = TriageUrgency.STANDARD_CARE,
          isRedFlag = false,
          redFlagHeadline = null,
          redFlagGuidance = null,
          detectedSpecialty = "General Medicine",
          requiredEquipment = listOf("24/7 Emergency", "Urgent Care", "Diagnostics"),
          clinicalSummary =
            "Symptom intake organized for clinical evaluation (no diagnosis generated). Matched nearby multispecialty and urgent care facilities by distance and availability.",
          rankedHospitalIds = ranked.filter { id -> hospitals.any { it.id == id } },
          matchReasons =
            mapOf(
              "metro_general" to "Broadest Multispecialty & Diagnostic Coverage",
              "citywest_clinic" to "Fastest Urgent Care access nearby (4 mins)",
              "st_jude" to "24/7 Emergency & Cardiac specialty",
              "apex_ortho" to "Specialized Ortho & Neuro diagnostics",
            ),
          isSimulatedFallback = true,
        )
      }
    }
  }
}
