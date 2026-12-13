package com.example.data.remote

import com.example.model.ActivityChecklistItem
import com.example.model.Doctor
import com.example.model.Hospital
import com.example.model.MedicationItem
import com.example.model.PostCallSummary
import com.example.model.PreArrivalStage
import com.example.model.RecoveryPlan
import com.example.model.TriageAssessment
import com.example.model.UserProfile
import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** REST contract. The reference server lives in `/backend` (see its README). */
interface CureConnectApi {
  @GET("api/hospitals") suspend fun getHospitals(): List<Hospital>

  @GET("api/doctors") suspend fun getDoctors(): List<Doctor>

  @PUT("api/doctors/{id}/follow")
  suspend fun setDoctorFollowed(@Path("id") id: String, @Body body: FollowRequest): Doctor

  @GET("api/recovery-plan") suspend fun getRecoveryPlan(): RecoveryPlan

  @PUT("api/medications/{id}")
  suspend fun setMedicationTaken(
    @Path("id") id: String,
    @Body body: MedicationTakenRequest,
  ): MedicationItem

  @PUT("api/activities/{id}")
  suspend fun setActivityCompleted(
    @Path("id") id: String,
    @Body body: ActivityCompletedRequest,
  ): ActivityChecklistItem

  @GET("api/profile") suspend fun getProfile(): UserProfile

  @PUT("api/profile") suspend fun updateProfile(@Body profile: UserProfile): UserProfile

  @POST("api/triage/assess") suspend fun assessSymptoms(@Body body: AssessRequest): TriageAssessment

  @POST("api/pre-arrival-alerts")
  suspend fun createPreArrivalAlert(@Body body: PreArrivalAlertRequest): PreArrivalAlertDto

  @GET("api/pre-arrival-alerts/{id}")
  suspend fun getPreArrivalAlert(@Path("id") id: String): PreArrivalAlertDto

  /** Idempotent: [id] is generated on the device, so retries never create duplicates. */
  @PUT("api/consultations/{id}")
  suspend fun uploadConsultation(
    @Path("id") id: String,
    @Body body: ConsultationUpload,
  ): PostCallSummary
}

@JsonClass(generateAdapter = true) data class FollowRequest(val followed: Boolean)

@JsonClass(generateAdapter = true) data class MedicationTakenRequest(val isTaken: Boolean)

@JsonClass(generateAdapter = true) data class ActivityCompletedRequest(val isCompleted: Boolean)

@JsonClass(generateAdapter = true) data class AssessRequest(val query: String)

@JsonClass(generateAdapter = true)
data class PreArrivalAlertRequest(val hospitalId: String, val doctorId: String?)

@JsonClass(generateAdapter = true)
data class PreArrivalAlertDto(
  val id: String,
  val hospitalId: String,
  val doctorId: String?,
  val stage: PreArrivalStage,
  val bay: String?,
)

@JsonClass(generateAdapter = true)
data class ConsultationUpload(
  val doctorId: String,
  val durationSeconds: Int,
  val summary: PostCallSummary,
)
