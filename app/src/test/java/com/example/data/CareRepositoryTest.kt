package com.example.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.CureConnectDatabase
import com.example.model.PlanTier
import com.example.model.PostCallSummary
import com.example.model.TriageUrgency
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CareRepositoryTest {

  private lateinit var db: CureConnectDatabase
  private lateinit var api: FakeCureConnectApi
  private lateinit var repo: CareRepository

  @Before
  fun setUp() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db =
      Room.inMemoryDatabaseBuilder(context, CureConnectDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    api = FakeCureConnectApi()
    repo = CareRepository(db, api, SampleAiTriageRepository(), clock = { 1_000L }, newId = { "consult-1" })
  }

  @After
  fun tearDown() {
    db.close()
  }

  private val summary =
    PostCallSummary(
      doctorName = "Dr. Priya Nair",
      specialty = "Interventional Cardiologist",
      hospitalName = "St. Jude Heart & Vascular Institute",
      durationFormatted = "01:05",
      feeUsd = 60,
      clinicalNotes = "notes",
      ePrescriptionItems = listOf("a", "b"),
      followUpAdvice = "advice",
      isPriorityConnect = false,
    )

  // ---- seeding / mapping round trip ----

  @Test
  fun seedIfEmpty_roundTripsDemoDataExactlyAndOnlyOnce() = runTest {
    repo.seedIfEmpty()
    repo.seedIfEmpty()

    assertEquals(DemoSeedData.hospitals, repo.hospitals.first())
    assertEquals(DemoSeedData.doctors, repo.doctors.first())
    assertEquals(DemoSeedData.initialRecoveryPlan, repo.recoveryPlan.first())
    assertEquals(DemoSeedData.initialUserProfile, repo.userProfile.first())
  }

  // ---- offline-first writes ----

  @Test
  fun followDoctor_offline_keepsLocalChange_thenSyncsOnce() = runTest {
    repo.seedIfEmpty()
    api.offline = true

    repo.setDoctorFollowed("dr_marcus_vance", true)

    assertTrue(repo.doctors.first().first { it.id == "dr_marcus_vance" }.isFollowed)
    assertTrue(api.followCalls.isEmpty())

    api.offline = false
    repo.syncPending()
    assertEquals(listOf("dr_marcus_vance" to true), api.followCalls)

    repo.syncPending() // nothing left pending
    assertEquals(1, api.followCalls.size)
  }

  @Test
  fun permanentRejection_stopsRetrying() = runTest {
    repo.seedIfEmpty()
    api.writeError = FakeCureConnectApi.httpError(404)
    repo.setDoctorFollowed("dr_marcus_vance", true)

    api.writeError = null
    repo.syncPending()

    assertTrue(api.followCalls.isEmpty())
  }

  @Test
  fun planTierChange_isStoredAndPushed() = runTest {
    repo.seedIfEmpty()
    repo.setPlanTier(PlanTier.CORE)

    assertEquals(PlanTier.CORE, repo.userProfile.first()?.planTier)
    assertEquals(PlanTier.CORE, api.profile.planTier)
  }

  // ---- refresh ----

  @Test
  fun refresh_pullsServerData() = runTest {
    repo.seedIfEmpty()
    api.hospitals = DemoSeedData.hospitals.take(2)

    assertTrue(repo.refresh().isSuccess)

    assertEquals(2, repo.hospitals.first().size)
  }

  @Test
  fun refresh_offline_failsAndKeepsSavedData() = runTest {
    repo.seedIfEmpty()
    api.offline = true

    assertTrue(repo.refresh().isFailure)

    assertEquals(DemoSeedData.hospitals, repo.hospitals.first())
  }

  @Test
  fun refresh_ignoresEmptyHospitalList() = runTest {
    repo.seedIfEmpty()
    api.hospitals = emptyList()

    repo.refresh()

    assertEquals(DemoSeedData.hospitals.size, repo.hospitals.first().size)
  }

  @Test
  fun refresh_doesNotClobberUnsyncedEdits() = runTest {
    repo.seedIfEmpty()
    api.failWrites = true // edit stays pending, but reads still work
    repo.setMedicationTaken("med_metoprolol_pm", true)

    repo.refresh() // server still says isTaken = false

    val med = repo.recoveryPlan.first()!!.medications.first { it.id == "med_metoprolol_pm" }
    assertTrue(med.isTaken)

    api.failWrites = false
    repo.syncPending()
    assertEquals(listOf("med_metoprolol_pm" to true), api.medicationCalls)
  }

  // ---- triage ----

  @Test
  fun triage_serverDown_fallsBackToOnDeviceEngine() = runTest {
    repo.seedIfEmpty()
    api.offline = true

    val result = repo.assessSymptoms("High fever & dehydration", DemoSeedData.hospitals)

    assertTrue(result.isSimulatedFallback)
    assertEquals("citywest_clinic", result.rankedHospitalIds.first())
  }

  @Test
  fun triage_usesServerResultWhenAvailable() = runTest {
    val onDevice = SampleAiTriageRepository().assessSymptoms("High fever", DemoSeedData.hospitals)
    api.assessment = onDevice.copy(detectedSpecialty = "From Server", isSimulatedFallback = false)

    val result = repo.assessSymptoms("High fever", DemoSeedData.hospitals)

    assertEquals("From Server", result.detectedSpecialty)
    assertFalse(result.isSimulatedFallback)
  }

  @Test
  fun triage_redFlagNeverDowngradedByServer() = runTest {
    val benign = SampleAiTriageRepository().assessSymptoms("High fever", DemoSeedData.hospitals)
    api.assessment = benign.copy(isSimulatedFallback = false)

    val result = repo.assessSymptoms("Suspected heart pain / chest tightness", DemoSeedData.hospitals)

    assertTrue(result.isRedFlag)
    assertEquals(TriageUrgency.EMERGENCY_RED_FLAG, result.urgency)
  }

  // ---- chat history + consultations ----

  @Test
  fun consultation_savedLocally_uploadedLaterWithSameId() = runTest {
    api.offline = true
    repo.saveConsultation("dr_priya_nair", 65, summary)

    assertEquals(listOf(summary), repo.consultations.first())
    assertTrue(api.uploads.isEmpty())

    api.offline = false
    repo.syncPending()
    repo.syncPending()

    assertEquals(1, api.uploads.size)
    assertEquals("consult-1", api.uploads.single().first)
    assertEquals("dr_priya_nair", api.uploads.single().second.doctorId)
    assertEquals(65, api.uploads.single().second.durationSeconds)
  }

  @Test
  fun triageMessages_persistInOrder() = runTest {
    repo.addTriageMessage(com.example.model.TriageMessage("m1", true, "hello", "me"))
    repo.addTriageMessage(com.example.model.TriageMessage("m2", false, "hi", "bot"))

    assertEquals(listOf("m1", "m2"), repo.triageMessages.first().map { it.id })

    repo.clearTriageHistory()
    assertTrue(repo.triageMessages.first().isEmpty())
  }
}
