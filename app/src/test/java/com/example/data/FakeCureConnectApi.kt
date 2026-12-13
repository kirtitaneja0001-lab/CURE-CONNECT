package com.example.data

import com.example.data.remote.ActivityCompletedRequest
import com.example.data.remote.AssessRequest
import com.example.data.remote.ConsultationUpload
import com.example.data.remote.CureConnectApi
import com.example.data.remote.FollowRequest
import com.example.data.remote.MedicationTakenRequest
import com.example.data.remote.PreArrivalAlertDto
import com.example.data.remote.PreArrivalAlertRequest
import com.example.model.ActivityChecklistItem
import com.example.model.Doctor
import com.example.model.Hospital
import com.example.model.MedicationItem
import com.example.model.PostCallSummary
import com.example.model.PreArrivalStage
import com.example.model.RecoveryPlan
import com.example.model.TriageAssessment
import com.example.model.UserProfile
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** In-memory [CureConnectApi] for repository tests. */
class FakeCureConnectApi : CureConnectApi {
  /** Every call throws an [IOException]. */
  var offline = false
  /** Only writes (PUT/POST) throw an [IOException]; reads still work. */
  var failWrites = false
  /** If set, writes throw this instead (e.g. a 404 [HttpException]). */
  var writeError: Exception? = null

  var hospitals: List<Hospital> = DemoSeedData.hospitals
  var doctors: List<Doctor> = DemoSeedData.doctors
  var plan: RecoveryPlan = DemoSeedData.initialRecoveryPlan
  var profile: UserProfile = DemoSeedData.initialUserProfile
  var assessment: TriageAssessment? = null

  val followCalls = mutableListOf<Pair<String, Boolean>>()
  val medicationCalls = mutableListOf<Pair<String, Boolean>>()
  val uploads = mutableListOf<Pair<String, ConsultationUpload>>()

  private fun read() {
    if (offline) throw IOException("offline")
  }

  private fun write() {
    read()
    writeError?.let { throw it }
    if (failWrites) throw IOException("write failed")
  }

  override suspend fun getHospitals(): List<Hospital> = hospitals.also { read() }

  override suspend fun getDoctors(): List<Doctor> = doctors.also { read() }

  override suspend fun setDoctorFollowed(id: String, body: FollowRequest): Doctor {
    write()
    followCalls += id to body.followed
    return doctors.first { it.id == id }.copy(isFollowed = body.followed)
  }

  override suspend fun getRecoveryPlan(): RecoveryPlan = plan.also { read() }

  override suspend fun setMedicationTaken(id: String, body: MedicationTakenRequest): MedicationItem {
    write()
    medicationCalls += id to body.isTaken
    return plan.medications.first { it.id == id }.copy(isTaken = body.isTaken)
  }

  override suspend fun setActivityCompleted(
    id: String,
    body: ActivityCompletedRequest,
  ): ActivityChecklistItem {
    write()
    return plan.activityChecklist.first { it.id == id }.copy(isCompleted = body.isCompleted)
  }

  override suspend fun getProfile(): UserProfile = profile.also { read() }

  override suspend fun updateProfile(profile: UserProfile): UserProfile {
    write()
    this.profile = profile
    return profile
  }

  override suspend fun assessSymptoms(body: AssessRequest): TriageAssessment {
    read()
    return assessment ?: throw IOException("no triage configured")
  }

  override suspend fun createPreArrivalAlert(body: PreArrivalAlertRequest): PreArrivalAlertDto {
    write()
    return PreArrivalAlertDto("alert-1", body.hospitalId, body.doctorId, PreArrivalStage.SENT, null)
  }

  override suspend fun getPreArrivalAlert(id: String): PreArrivalAlertDto {
    read()
    return PreArrivalAlertDto(id, "st_jude", null, PreArrivalStage.BAY_ASSIGNED, "ER Bay 4")
  }

  override suspend fun uploadConsultation(id: String, body: ConsultationUpload): PostCallSummary {
    write()
    uploads += id to body
    return body.summary
  }

  companion object {
    fun httpError(code: Int) =
      HttpException(Response.error<Any>(code, "{}".toResponseBody("application/json".toMediaType())))
  }
}
