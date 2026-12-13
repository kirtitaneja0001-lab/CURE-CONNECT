package com.example.data.local

import com.example.model.ActivityChecklistItem
import com.example.model.CareInstruction
import com.example.model.CostBreakdown
import com.example.model.Doctor
import com.example.model.Hospital
import com.example.model.MedicationItem
import com.example.model.PostCallSummary
import com.example.model.RecoveryPlan
import com.example.model.TriageMessage
import com.example.model.UserProfile

// ---- Hospital ----
fun Hospital.toEntity(order: Int) =
  HospitalEntity(
    id = id,
    name = name,
    shortName = shortName,
    distanceKm = distanceKm,
    etaMinutes = etaMinutes,
    rating = rating,
    reviewCount = reviewCount,
    specialtyTags = specialtyTags,
    equipmentTags = equipmentTags,
    facilities = facilities,
    facilityFeeMin = costBreakdown.facilityFeeMin,
    facilityFeeMax = costBreakdown.facilityFeeMax,
    consultationMin = costBreakdown.consultationMin,
    consultationMax = costBreakdown.consultationMax,
    diagnosticsMin = costBreakdown.diagnosticsMin,
    diagnosticsMax = costBreakdown.diagnosticsMax,
    treatmentMin = costBreakdown.treatmentMin,
    treatmentMax = costBreakdown.treatmentMax,
    address = address,
    trafficSummary = trafficSummary,
    routeSteps = routeSteps,
    is24x7Emergency = is24x7Emergency,
    sortOrder = order,
  )

fun HospitalEntity.toModel() =
  Hospital(
    id = id,
    name = name,
    shortName = shortName,
    distanceKm = distanceKm,
    etaMinutes = etaMinutes,
    rating = rating,
    reviewCount = reviewCount,
    specialtyTags = specialtyTags,
    equipmentTags = equipmentTags,
    facilities = facilities,
    costBreakdown =
      CostBreakdown(
        facilityFeeMin = facilityFeeMin,
        facilityFeeMax = facilityFeeMax,
        consultationMin = consultationMin,
        consultationMax = consultationMax,
        diagnosticsMin = diagnosticsMin,
        diagnosticsMax = diagnosticsMax,
        treatmentMin = treatmentMin,
        treatmentMax = treatmentMax,
      ),
    address = address,
    trafficSummary = trafficSummary,
    routeSteps = routeSteps,
    is24x7Emergency = is24x7Emergency,
  )

// ---- Doctor ----
fun Doctor.toEntity(order: Int, pendingSync: Boolean = false) =
  DoctorEntity(
    id = id,
    name = name,
    specialty = specialty,
    specialtyCategory = specialtyCategory,
    hospitalId = hospitalId,
    hospitalName = hospitalName,
    experienceYears = experienceYears,
    dutyLabel = dutyLabel,
    dutyState = dutyState,
    visitCount = visitCount,
    isFollowed = isFollowed,
    consultFeeUsd = consultFeeUsd,
    credentials = credentials,
    nextAvailableNote = nextAvailableNote,
    sortOrder = order,
    pendingSync = pendingSync,
  )

fun DoctorEntity.toModel() =
  Doctor(
    id = id,
    name = name,
    specialty = specialty,
    specialtyCategory = specialtyCategory,
    hospitalId = hospitalId,
    hospitalName = hospitalName,
    experienceYears = experienceYears,
    dutyLabel = dutyLabel,
    dutyState = dutyState,
    visitCount = visitCount,
    isFollowed = isFollowed,
    consultFeeUsd = consultFeeUsd,
    credentials = credentials,
    nextAvailableNote = nextAvailableNote,
  )

// ---- Recovery plan ----
fun MedicationItem.toEntity(order: Int, pendingSync: Boolean = false) =
  MedicationEntity(id, name, dosage, timeSlot, scheduledTime, mealRule, isTaken, order, pendingSync)

fun MedicationEntity.toModel() =
  MedicationItem(id, name, dosage, timeSlot, scheduledTime, mealRule, isTaken)

fun CareInstruction.toEntity(order: Int) =
  CareInstructionEntity(
    id, category, title, details, restrictionNote, prescribedBy, prescribedDate, order,
  )

fun CareInstructionEntity.toModel() =
  CareInstruction(id, category, title, details, restrictionNote, prescribedBy, prescribedDate)

fun ActivityChecklistItem.toEntity(order: Int, pendingSync: Boolean = false) =
  ActivityEntity(id, title, subtitle, isCompleted, order, pendingSync)

fun ActivityEntity.toModel() = ActivityChecklistItem(id, title, subtitle, isCompleted)

fun RecoveryPlan.toPlanEntity() =
  RecoveryPlanEntity(
    conditionTitle = conditionTitle,
    dischargeSummary = dischargeSummary,
    prescribedBy = prescribedBy,
    dischargeDateLabel = dischargeDateLabel,
    dietRules = dietRules,
  )

fun assembleRecoveryPlan(
  plan: RecoveryPlanEntity,
  medications: List<MedicationEntity>,
  instructions: List<CareInstructionEntity>,
  activities: List<ActivityEntity>,
) =
  RecoveryPlan(
    conditionTitle = plan.conditionTitle,
    dischargeSummary = plan.dischargeSummary,
    prescribedBy = plan.prescribedBy,
    dischargeDateLabel = plan.dischargeDateLabel,
    medications = medications.map { it.toModel() },
    instructions = instructions.map { it.toModel() },
    dietRules = plan.dietRules,
    activityChecklist = activities.map { it.toModel() },
  )

// ---- Profile ----
fun UserProfile.toEntity(pendingSync: Boolean = false) =
  UserProfileEntity(
    name = name,
    age = age,
    location = location,
    planTier = planTier,
    personalizationConsent = personalizationConsent,
    pendingSync = pendingSync,
  )

fun UserProfileEntity.toModel() = UserProfile(name, age, location, planTier, personalizationConsent)

// ---- Triage chat ----
fun TriageMessage.toEntity(createdAt: Long) =
  TriageMessageEntity(id, isUser, text, timestampLabel, createdAt)

fun TriageMessageEntity.toModel() = TriageMessage(id, isUser, text, timestampLabel)

// ---- Consultations ----
fun ConsultationEntity.toModel() =
  PostCallSummary(
    doctorName = doctorName,
    specialty = specialty,
    hospitalName = hospitalName,
    durationFormatted = durationFormatted,
    feeUsd = feeUsd,
    clinicalNotes = clinicalNotes,
    ePrescriptionItems = ePrescriptionItems,
    followUpAdvice = followUpAdvice,
    isPriorityConnect = isPriorityConnect,
  )
