package com.example.model

import com.squareup.moshi.JsonClass

enum class PlanTier(val label: String) {
  CORE("Free / Core"),
  PLUS("Plus Member"),
}

enum class MainTab(val label: String) {
  EMERGENCY("Emergency & Care"),
  MY_DOCTORS("My Doctors"),
  RECOVERY("Recovery Plan"),
  TELE_CONSULT("Tele-Consult"),
}

@JsonClass(generateAdapter = true)
data class UserProfile(
  val name: String,
  val age: Int,
  val location: String,
  val planTier: PlanTier,
  val personalizationConsent: Boolean,
)

enum class AvailabilityTone {
  AVAILABLE,
  BUSY,
  UNAVAILABLE,
}

@JsonClass(generateAdapter = true)
data class HospitalFacility(
  val name: String,
  val statusText: String,
  val tone: AvailabilityTone,
)

@JsonClass(generateAdapter = true)
data class CostBreakdown(
  val facilityFeeMin: Int,
  val facilityFeeMax: Int,
  val consultationMin: Int,
  val consultationMax: Int,
  val diagnosticsMin: Int,
  val diagnosticsMax: Int,
  val treatmentMin: Int,
  val treatmentMax: Int,
) {
  val totalMin: Int
    get() = facilityFeeMin + consultationMin + diagnosticsMin + treatmentMin

  val totalMax: Int
    get() = facilityFeeMax + consultationMax + diagnosticsMax + treatmentMax
}

@JsonClass(generateAdapter = true)
data class RouteStep(
  val instruction: String,
  val distanceLabel: String,
)

@JsonClass(generateAdapter = true)
data class Hospital(
  val id: String,
  val name: String,
  val shortName: String,
  val distanceKm: Double,
  val etaMinutes: Int,
  val rating: Double,
  val reviewCount: Int,
  val specialtyTags: List<String>,
  val equipmentTags: List<String>,
  val facilities: List<HospitalFacility>,
  val costBreakdown: CostBreakdown,
  val address: String,
  val trafficSummary: String,
  val routeSteps: List<RouteStep>,
  val is24x7Emergency: Boolean,
)

enum class DoctorDutyState {
  AVAILABLE_NOW,
  ON_DUTY,
  IN_SURGERY,
  AVAILABLE_SOON,
}

@JsonClass(generateAdapter = true)
data class Doctor(
  val id: String,
  val name: String,
  val specialty: String,
  val specialtyCategory: String,
  val hospitalId: String,
  val hospitalName: String,
  val experienceYears: Int,
  val dutyLabel: String,
  val dutyState: DoctorDutyState,
  val visitCount: Int,
  val isFollowed: Boolean,
  val consultFeeUsd: Int,
  val credentials: String,
  val nextAvailableNote: String,
)

enum class TriageUrgency {
  EMERGENCY_RED_FLAG,
  URGENT_SPECIALTY,
  STANDARD_CARE,
}

data class TriageMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
  val timestampLabel: String,
)

@JsonClass(generateAdapter = true)
data class TriageAssessment(
  val query: String,
  val urgency: TriageUrgency,
  val isRedFlag: Boolean,
  val redFlagHeadline: String?,
  val redFlagGuidance: String?,
  val detectedSpecialty: String,
  val requiredEquipment: List<String>,
  val clinicalSummary: String,
  val rankedHospitalIds: List<String>,
  val matchReasons: Map<String, String>,
  val isSimulatedFallback: Boolean = true,
)

enum class PreArrivalStage(val stepIndex: Int, val label: String) {
  IDLE(0, "Not Sent"),
  SENT(1, "Pre-Arrival Alert Sent"),
  ACKNOWLEDGED(2, "Acknowledged by ER & Specialist"),
  BAY_ASSIGNED(3, "Bay Assigned & Team Ready"),
}

enum class TimeSlot(val label: String) {
  MORNING("Morning"),
  AFTERNOON("Afternoon"),
  NIGHT("Night"),
}

@JsonClass(generateAdapter = true)
data class MedicationItem(
  val id: String,
  val name: String,
  val dosage: String,
  val timeSlot: TimeSlot,
  val scheduledTime: String,
  val mealRule: String,
  val isTaken: Boolean,
)

@JsonClass(generateAdapter = true)
data class CareInstruction(
  val id: String,
  val category: String,
  val title: String,
  val details: String,
  val restrictionNote: String?,
  val prescribedBy: String,
  val prescribedDate: String,
)

@JsonClass(generateAdapter = true)
data class ActivityChecklistItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val isCompleted: Boolean,
)

@JsonClass(generateAdapter = true)
data class RecoveryPlan(
  val conditionTitle: String,
  val dischargeSummary: String,
  val prescribedBy: String,
  val dischargeDateLabel: String,
  val medications: List<MedicationItem>,
  val instructions: List<CareInstruction>,
  val dietRules: List<String>,
  val activityChecklist: List<ActivityChecklistItem>,
)

@JsonClass(generateAdapter = true)
data class PostCallSummary(
  val doctorName: String,
  val specialty: String,
  val hospitalName: String,
  val durationFormatted: String,
  val feeUsd: Int,
  val clinicalNotes: String,
  val ePrescriptionItems: List<String>,
  val followUpAdvice: String,
  val isPriorityConnect: Boolean,
)

data class ActiveCallSession(
  val doctor: Doctor,
  val isPriorityConnect: Boolean,
  val isConnectingQueue: Boolean,
  val queueSecondsRemaining: Int,
  val callDurationSeconds: Int,
  val isMuted: Boolean,
  val isVideoEnabled: Boolean,
  val isSpeakerOn: Boolean,
)
