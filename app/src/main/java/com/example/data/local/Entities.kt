package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.DoctorDutyState
import com.example.model.HospitalFacility
import com.example.model.PlanTier
import com.example.model.RouteStep
import com.example.model.TimeSlot

/**
 * Room tables. `pendingSync = true` means the user changed the row locally and the change has
 * not been confirmed by the API yet; the repository retries those on the next sync.
 */

@Entity(tableName = "hospitals")
data class HospitalEntity(
  @PrimaryKey val id: String,
  val name: String,
  val shortName: String,
  val distanceKm: Double,
  val etaMinutes: Int,
  val rating: Double,
  val reviewCount: Int,
  val specialtyTags: List<String>,
  val equipmentTags: List<String>,
  val facilities: List<HospitalFacility>,
  val facilityFeeMin: Int,
  val facilityFeeMax: Int,
  val consultationMin: Int,
  val consultationMax: Int,
  val diagnosticsMin: Int,
  val diagnosticsMax: Int,
  val treatmentMin: Int,
  val treatmentMax: Int,
  val address: String,
  val trafficSummary: String,
  val routeSteps: List<RouteStep>,
  val is24x7Emergency: Boolean,
  /** Preserves the original list order from the API. */
  val sortOrder: Int,
)

@Entity(tableName = "doctors", indices = [Index("hospitalId")])
data class DoctorEntity(
  @PrimaryKey val id: String,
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
  val sortOrder: Int,
  val pendingSync: Boolean = false,
)

/** Single-row table (id is always 1). */
@Entity(tableName = "recovery_plan")
data class RecoveryPlanEntity(
  @PrimaryKey val id: Int = 1,
  val conditionTitle: String,
  val dischargeSummary: String,
  val prescribedBy: String,
  val dischargeDateLabel: String,
  val dietRules: List<String>,
)

@Entity(tableName = "medications")
data class MedicationEntity(
  @PrimaryKey val id: String,
  val name: String,
  val dosage: String,
  val timeSlot: TimeSlot,
  val scheduledTime: String,
  val mealRule: String,
  val isTaken: Boolean,
  val sortOrder: Int,
  val pendingSync: Boolean = false,
)

@Entity(tableName = "care_instructions")
data class CareInstructionEntity(
  @PrimaryKey val id: String,
  val category: String,
  val title: String,
  val details: String,
  val restrictionNote: String?,
  val prescribedBy: String,
  val prescribedDate: String,
  val sortOrder: Int,
)

@Entity(tableName = "activities")
data class ActivityEntity(
  @PrimaryKey val id: String,
  val title: String,
  val subtitle: String,
  val isCompleted: Boolean,
  val sortOrder: Int,
  val pendingSync: Boolean = false,
)

/** Single-row table (id is always 1). */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
  @PrimaryKey val id: Int = 1,
  val name: String,
  val age: Int,
  val location: String,
  val planTier: PlanTier,
  val personalizationConsent: Boolean,
  val pendingSync: Boolean = false,
)

@Entity(tableName = "triage_messages")
data class TriageMessageEntity(
  @PrimaryKey val id: String,
  val isUser: Boolean,
  val text: String,
  val timestampLabel: String,
  val createdAt: Long,
)

/** Completed tele-consults. `id` is a client-generated UUID so uploads are idempotent. */
@Entity(tableName = "consultations")
data class ConsultationEntity(
  @PrimaryKey val id: String,
  val doctorId: String,
  val doctorName: String,
  val specialty: String,
  val hospitalName: String,
  val durationFormatted: String,
  val durationSeconds: Int,
  val feeUsd: Int,
  val clinicalNotes: String,
  val ePrescriptionItems: List<String>,
  val followUpAdvice: String,
  val isPriorityConnect: Boolean,
  val createdAt: Long,
  val pendingSync: Boolean = false,
)
