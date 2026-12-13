package com.example.data

import com.example.data.remote.PreArrivalAlertDto
import com.example.model.Doctor
import com.example.model.Hospital
import com.example.model.PreArrivalStage
import com.example.model.RecoveryPlan
import com.example.model.TriageAssessment
import com.example.model.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Parses the JSON fixtures in `src/test/resources/contract` (generated from the reference backend's
 * seed + triage engine in `/backend`) with the app's Moshi models. If the server and the models
 * drift apart, these fail instead of the app crashing on a device.
 */
class ApiContractTest {

  private val moshi = Moshi.Builder().build()

  private fun fixture(name: String): String =
    requireNotNull(javaClass.classLoader?.getResource("contract/$name")) { "missing $name" }.readText()

  private inline fun <reified T : Any> parse(name: String): T =
    requireNotNull(moshi.adapter(T::class.java).fromJson(fixture(name)))

  private inline fun <reified T : Any> parseList(name: String): List<T> =
    requireNotNull(
      moshi.adapter<List<T>>(Types.newParameterizedType(List::class.java, T::class.java))
        .fromJson(fixture(name))
    )

  @Test
  fun hospitals_matchBundledDemoData() {
    assertEquals(DemoSeedData.hospitals, parseList<Hospital>("hospitals.json"))
  }

  @Test
  fun doctors_matchBundledDemoData() {
    assertEquals(DemoSeedData.doctors, parseList<Doctor>("doctors.json"))
  }

  @Test
  fun recoveryPlan_matchesBundledDemoData() {
    assertEquals(DemoSeedData.initialRecoveryPlan, parse<RecoveryPlan>("recovery-plan.json"))
  }

  @Test
  fun profile_matchesBundledDemoData() {
    assertEquals(DemoSeedData.initialUserProfile, parse<UserProfile>("profile.json"))
  }

  @Test
  fun triageRedFlag_parsesAndIsNotMarkedSimulated() {
    val result = parse<TriageAssessment>("triage-red-flag.json")
    assertTrue(result.isRedFlag)
    assertEquals("st_jude", result.rankedHospitalIds.first())
    assertEquals(false, result.isSimulatedFallback)
  }

  @Test
  fun preArrivalAlert_parses() {
    val alert = parse<PreArrivalAlertDto>("pre-arrival-alert.json")
    assertEquals(PreArrivalStage.BAY_ASSIGNED, alert.stage)
    assertEquals("ER Bay 4", alert.bay)
  }
}
