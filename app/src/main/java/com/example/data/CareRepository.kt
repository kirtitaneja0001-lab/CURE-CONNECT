package com.example.data

import androidx.room.withTransaction
import com.example.data.local.ConsultationEntity
import com.example.data.local.CureConnectDatabase
import com.example.data.local.assembleRecoveryPlan
import com.example.data.local.toEntity
import com.example.data.local.toModel
import com.example.data.local.toPlanEntity
import com.example.data.remote.ActivityCompletedRequest
import com.example.data.remote.AssessRequest
import com.example.data.remote.ConsultationUpload
import com.example.data.remote.CureConnectApi
import com.example.data.remote.FollowRequest
import com.example.data.remote.MedicationTakenRequest
import com.example.data.remote.PreArrivalAlertDto
import com.example.data.remote.PreArrivalAlertRequest
import com.example.model.Doctor
import com.example.model.Hospital
import com.example.model.PlanTier
import com.example.model.PostCallSummary
import com.example.model.RecoveryPlan
import com.example.model.TriageAssessment
import com.example.model.TriageMessage
import com.example.model.UserProfile
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException

/**
 * Offline-first data layer.
 *
 * - **Reads** always come from Room (flows), so the app works with no network.
 * - **Writes** hit Room immediately, are flagged `pendingSync`, then pushed to the API; if the push
 *   fails they are retried by [syncPending] / [refresh].
 * - **Refresh** pulls the latest data from the API into Room without clobbering unsynced edits.
 * - **Triage** asks the API but never leaves the user waiting: a red flag detected on-device is
 *   returned immediately, and any server failure or slow response falls back to the on-device
 *   rules engine.
 */
class CareRepository(
  private val db: CureConnectDatabase,
  private val api: CureConnectApi,
  private val localTriage: AiTriageRepository = SampleAiTriageRepository(),
  private val clock: () -> Long = System::currentTimeMillis,
  private val newId: () -> String = { UUID.randomUUID().toString() },
) {
  private val hospitalDao = db.hospitalDao()
  private val doctorDao = db.doctorDao()
  private val recoveryDao = db.recoveryDao()
  private val profileDao = db.profileDao()
  private val triageDao = db.triageDao()
  private val consultationDao = db.consultationDao()

  // ---------------------------------------------------------------- observe (Room → UI)

  val hospitals: Flow<List<Hospital>> =
    hospitalDao.observeAll().map { rows -> rows.map { it.toModel() } }

  val doctors: Flow<List<Doctor>> =
    doctorDao.observeAll().map { rows -> rows.map { it.toModel() } }

  val recoveryPlan: Flow<RecoveryPlan?> =
    combine(
      recoveryDao.observePlan(),
      recoveryDao.observeMedications(),
      recoveryDao.observeInstructions(),
      recoveryDao.observeActivities(),
    ) { plan, meds, instructions, activities ->
      plan?.let { assembleRecoveryPlan(it, meds, instructions, activities) }
    }

  val userProfile: Flow<UserProfile?> = profileDao.observe().map { it?.toModel() }

  val triageMessages: Flow<List<TriageMessage>> =
    triageDao.observeMessages().map { rows -> rows.map { it.toModel() } }

  val consultations: Flow<List<PostCallSummary>> =
    consultationDao.observeAll().map { rows -> rows.map { it.toModel() } }

  // ---------------------------------------------------------------- seed + sync

  /**
   * First launch only: fills empty tables with [DemoSeedData] so the app is usable before the
   * first network response. Remove this (or point it at empty defaults) for production.
   */
  suspend fun seedIfEmpty() {
    db.withTransaction {
      if (hospitalDao.count() == 0) {
        hospitalDao.insertAll(DemoSeedData.hospitals.mapIndexed { i, h -> h.toEntity(i) })
      }
      if (doctorDao.count() == 0) {
        doctorDao.insertAll(DemoSeedData.doctors.mapIndexed { i, d -> d.toEntity(i) })
      }
      if (recoveryDao.planCount() == 0) storePlan(DemoSeedData.initialRecoveryPlan)
      if (profileDao.get() == null) {
        profileDao.upsert(DemoSeedData.initialUserProfile.toEntity())
      }
    }
  }

  /** Pushes unsynced local edits, then pulls fresh server data. Returns failure if offline. */
  suspend fun refresh(): Result<Unit> {
    syncPending()
    return try {
      val hospitals = api.getHospitals()
      val doctors = api.getDoctors()
      val plan = api.getRecoveryPlan()
      val profile = api.getProfile()

      db.withTransaction {
        // An empty list from the server must never wipe the facilities/doctors the user relies on.
        if (hospitals.isNotEmpty()) {
          hospitalDao.replaceAll(hospitals.mapIndexed { i, h -> h.toEntity(i) })
        }
        if (doctors.isNotEmpty()) {
          val pending = doctorDao.getPending().associateBy { it.id }
          doctorDao.replaceAll(
            doctors.mapIndexed { i, d ->
              val local = pending[d.id]
              if (local != null) d.copy(isFollowed = local.isFollowed).toEntity(i, pendingSync = true)
              else d.toEntity(i)
            }
          )
        }
        storePlan(plan, keepPending = true)
        if (profileDao.get()?.pendingSync != true) profileDao.upsert(profile.toEntity())
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /** Retries every locally-changed row that the server has not confirmed yet. */
  suspend fun syncPending() {
    for (d in doctorDao.getPending()) {
      attemptSync(markDone = { doctorDao.markSynced(d.id, d.isFollowed) }) {
        api.setDoctorFollowed(d.id, FollowRequest(d.isFollowed))
      }
    }
    for (m in recoveryDao.getPendingMedications()) {
      attemptSync(markDone = { recoveryDao.markMedicationSynced(m.id, m.isTaken) }) {
        api.setMedicationTaken(m.id, MedicationTakenRequest(m.isTaken))
      }
    }
    for (a in recoveryDao.getPendingActivities()) {
      attemptSync(markDone = { recoveryDao.markActivitySynced(a.id, a.isCompleted) }) {
        api.setActivityCompleted(a.id, ActivityCompletedRequest(a.isCompleted))
      }
    }
    profileDao.get()?.takeIf { it.pendingSync }?.let { p ->
      attemptSync(markDone = { profileDao.markSynced() }) { api.updateProfile(p.toModel()) }
    }
    for (c in consultationDao.getPending()) {
      attemptSync(markDone = { consultationDao.markSynced(c.id) }) {
        api.uploadConsultation(c.id, c.toUpload())
      }
    }
  }

  // ---------------------------------------------------------------- user edits

  suspend fun setDoctorFollowed(doctorId: String, followed: Boolean) {
    doctorDao.setFollowed(doctorId, followed, pending = true)
    attemptSync(markDone = { doctorDao.markSynced(doctorId, followed) }) {
      api.setDoctorFollowed(doctorId, FollowRequest(followed))
    }
  }

  suspend fun setMedicationTaken(medicationId: String, taken: Boolean) {
    recoveryDao.setMedicationTaken(medicationId, taken, pending = true)
    attemptSync(markDone = { recoveryDao.markMedicationSynced(medicationId, taken) }) {
      api.setMedicationTaken(medicationId, MedicationTakenRequest(taken))
    }
  }

  suspend fun setActivityCompleted(activityId: String, completed: Boolean) {
    recoveryDao.setActivityCompleted(activityId, completed, pending = true)
    attemptSync(markDone = { recoveryDao.markActivitySynced(activityId, completed) }) {
      api.setActivityCompleted(activityId, ActivityCompletedRequest(completed))
    }
  }

  suspend fun setPlanTier(tier: PlanTier) = updateProfile { it.copy(planTier = tier) }

  suspend fun setPersonalizationConsent(granted: Boolean) =
    updateProfile { it.copy(personalizationConsent = granted) }

  private suspend fun updateProfile(change: (UserProfile) -> UserProfile) {
    val current = profileDao.get()?.toModel() ?: return
    val updated = change(current)
    profileDao.upsert(updated.toEntity(pendingSync = true))
    attemptSync(markDone = { profileDao.markSynced() }) { api.updateProfile(updated) }
  }

  // ---------------------------------------------------------------- triage

  suspend fun assessSymptoms(query: String, hospitals: List<Hospital>): TriageAssessment =
    coroutineScope {
      val local = async { localTriage.assessSymptoms(query, hospitals) }
      val remote = async {
        withTimeoutOrNull(REMOTE_TRIAGE_TIMEOUT_MS) {
          try {
            api.assessSymptoms(AssessRequest(query))
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            null
          }
        }
      }
      val localResult = local.await()
      if (localResult.isRedFlag) {
        // Emergencies must never wait on the network.
        remote.cancel()
        return@coroutineScope localResult
      }
      remote.await() ?: localResult
    }

  suspend fun addTriageMessage(message: TriageMessage) {
    triageDao.insert(message.toEntity(createdAt = clock()))
  }

  suspend fun clearTriageHistory() = triageDao.clear()

  // ---------------------------------------------------------------- pre-arrival alerts

  /** Null when the server can't be reached; the caller then falls back to a simulated flow. */
  suspend fun createPreArrivalAlert(hospitalId: String, doctorId: String?): PreArrivalAlertDto? =
    orNull { api.createPreArrivalAlert(PreArrivalAlertRequest(hospitalId, doctorId)) }

  suspend fun getPreArrivalAlert(alertId: String): PreArrivalAlertDto? =
    orNull { api.getPreArrivalAlert(alertId) }

  // ---------------------------------------------------------------- tele-consult history

  suspend fun saveConsultation(doctorId: String, durationSeconds: Int, summary: PostCallSummary) {
    val entity =
      ConsultationEntity(
        id = newId(),
        doctorId = doctorId,
        doctorName = summary.doctorName,
        specialty = summary.specialty,
        hospitalName = summary.hospitalName,
        durationFormatted = summary.durationFormatted,
        durationSeconds = durationSeconds,
        feeUsd = summary.feeUsd,
        clinicalNotes = summary.clinicalNotes,
        ePrescriptionItems = summary.ePrescriptionItems,
        followUpAdvice = summary.followUpAdvice,
        isPriorityConnect = summary.isPriorityConnect,
        createdAt = clock(),
        pendingSync = true,
      )
    consultationDao.insert(entity)
    attemptSync(markDone = { consultationDao.markSynced(entity.id) }) {
      api.uploadConsultation(entity.id, entity.toUpload())
    }
  }

  // ---------------------------------------------------------------- helpers

  private suspend fun storePlan(plan: RecoveryPlan, keepPending: Boolean = false) {
    val pendingMeds =
      if (keepPending) recoveryDao.getPendingMedications().associateBy { it.id } else emptyMap()
    val pendingActs =
      if (keepPending) recoveryDao.getPendingActivities().associateBy { it.id } else emptyMap()

    recoveryDao.replacePlan(
      plan = plan.toPlanEntity(),
      medications =
        plan.medications.mapIndexed { i, m ->
          pendingMeds[m.id]?.let { m.copy(isTaken = it.isTaken).toEntity(i, pendingSync = true) }
            ?: m.toEntity(i)
        },
      instructions = plan.instructions.mapIndexed { i, c -> c.toEntity(i) },
      activities =
        plan.activityChecklist.mapIndexed { i, a ->
          pendingActs[a.id]?.let { a.copy(isCompleted = it.isCompleted).toEntity(i, pendingSync = true) }
            ?: a.toEntity(i)
        },
    )
  }

  private fun ConsultationEntity.toUpload() =
    ConsultationUpload(doctorId = doctorId, durationSeconds = durationSeconds, summary = toModel())

  private suspend fun <T> orNull(block: suspend () -> T): T? =
    try {
      block()
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      null
    }

  /**
   * Runs a network push, then [markDone] clears the row's `pendingSync` flag.
   *
   * Transient failures (offline, timeout, 5xx, 401) leave the row pending so it is retried on the
   * next sync. A 400/404 means the server will never accept this change, so the flag is cleared
   * too; otherwise we would retry forever. The next [refresh] then restores the server's value.
   */
  private suspend fun attemptSync(markDone: suspend () -> Unit, push: suspend () -> Unit) {
    try {
      push()
      markDone()
    } catch (e: CancellationException) {
      throw e
    } catch (e: HttpException) {
      if (e.code() == 400 || e.code() == 404) markDone()
    } catch (e: Exception) {
      // Offline / timeout: stay pending.
    }
  }

  private companion object {
    /** Max time a symptom check waits for the server before using the on-device engine. */
    const val REMOTE_TRIAGE_TIMEOUT_MS = 8_000L
  }
}
