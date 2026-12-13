package com.example

import com.example.data.DemoSeedData
import com.example.data.SampleAiTriageRepository
import com.example.model.TriageUrgency
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CarePulseTriageTest {

  private val repository = SampleAiTriageRepository()

  @Test
  fun cardiacChestPain_triggersImmediateRedFlagAndRanksStJudeFirst() = runTest {
    val result =
      repository.assessSymptoms(
        query = "Suspected heart pain / chest tightness",
        hospitals = DemoSeedData.hospitals,
      )

    assertTrue(result.isRedFlag)
    assertEquals(TriageUrgency.EMERGENCY_RED_FLAG, result.urgency)
    assertEquals("Cardiology", result.detectedSpecialty)
    assertEquals("st_jude", result.rankedHospitalIds.first())
    assertTrue(result.requiredEquipment.contains("Cath Lab"))
  }

  @Test
  fun ankleFracture_mapsToOrthopedicsAndRanksApexFirst() = runTest {
    val result =
      repository.assessSymptoms(
        query = "Severe ankle fracture",
        hospitals = DemoSeedData.hospitals,
      )

    assertFalse(result.isRedFlag)
    assertEquals("Orthopedics", result.detectedSpecialty)
    assertEquals("apex_ortho", result.rankedHospitalIds.first())
  }

  @Test
  fun feverDehydration_mapsToGeneralMedicineAndRanksCityWestFirst() = runTest {
    val result =
      repository.assessSymptoms(
        query = "High fever & dehydration",
        hospitals = DemoSeedData.hospitals,
      )

    assertFalse(result.isRedFlag)
    assertEquals("General Medicine", result.detectedSpecialty)
    assertEquals("citywest_clinic", result.rankedHospitalIds.first())
  }
}
