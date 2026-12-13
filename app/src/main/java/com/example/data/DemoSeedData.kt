package com.example.data

import com.example.model.ActivityChecklistItem
import com.example.model.AvailabilityTone
import com.example.model.CareInstruction
import com.example.model.CostBreakdown
import com.example.model.Doctor
import com.example.model.DoctorDutyState
import com.example.model.Hospital
import com.example.model.HospitalFacility
import com.example.model.MedicationItem
import com.example.model.PlanTier
import com.example.model.RecoveryPlan
import com.example.model.RouteStep
import com.example.model.TimeSlot
import com.example.model.UserProfile

object DemoSeedData {

  val initialUserProfile =
    UserProfile(
      name = "Alex Rivera",
      age = 42,
      location = "Sector 18 / Downtown Metro",
      planTier = PlanTier.PLUS,
      personalizationConsent = true,
    )

  val quickSymptomChips =
    listOf(
      "Suspected heart pain / chest tightness",
      "Severe ankle fracture",
      "High fever & dehydration",
      "Sudden severe headache & blurred vision",
    )

  val hospitals: List<Hospital> =
    listOf(
      Hospital(
        id = "st_jude",
        name = "St. Jude Heart & Vascular Institute",
        shortName = "St. Jude Heart",
        distanceKm = 1.8,
        etaMinutes = 6,
        rating = 4.9,
        reviewCount = 1280,
        specialtyTags = listOf("Cardiology", "Cardiac Surgery", "Emergency Medicine"),
        equipmentTags = listOf("Cath Lab", "Cardiac ICU", "24/7 Emergency", "ECG & Troponin"),
        facilities =
          listOf(
            HospitalFacility("Cath Lab", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("Cardiac ICU", "3 Beds Open", AvailabilityTone.AVAILABLE),
            HospitalFacility("24/7 Emergency", "Available", AvailabilityTone.AVAILABLE),
          ),
        costBreakdown =
          CostBreakdown(
            facilityFeeMin = 350,
            facilityFeeMax = 650,
            consultationMin = 150,
            consultationMax = 280,
            diagnosticsMin = 280,
            diagnosticsMax = 620,
            treatmentMin = 420,
            treatmentMax = 1250,
          ),
        address = "410 Meridian Cardiac Plaza, Sector 14",
        trafficSummary = "Clear route via Central Boulevard (light traffic)",
        routeSteps =
          listOf(
            RouteStep("Head north on Sector 18 Main Ave toward Metro Hub", "0.4 km"),
            RouteStep("Turn right onto Central Boulevard (express lane)", "1.1 km"),
            RouteStep("Arrive at St. Jude Emergency Bay Entrance", "0.3 km"),
          ),
        is24x7Emergency = true,
      ),
      Hospital(
        id = "metro_general",
        name = "Metro General Multispecialty Hospital",
        shortName = "Metro General",
        distanceKm = 3.4,
        etaMinutes = 11,
        rating = 4.7,
        reviewCount = 2410,
        specialtyTags = listOf("Internal Medicine", "Neurology", "Cardiology", "Trauma"),
        equipmentTags = listOf("Trauma Center", "MRI/CT", "Cath Lab", "ICU"),
        facilities =
          listOf(
            HospitalFacility("Trauma Center", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("MRI/CT", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("Cath Lab", "Busy - 45m wait", AvailabilityTone.BUSY),
          ),
        costBreakdown =
          CostBreakdown(
            facilityFeeMin = 260,
            facilityFeeMax = 490,
            consultationMin = 110,
            consultationMax = 220,
            diagnosticsMin = 230,
            diagnosticsMax = 510,
            treatmentMin = 250,
            treatmentMax = 680,
          ),
        address = "88 Civic Center Parkway, Downtown",
        trafficSummary = "Moderate flow near Civic Underpass (+2 min)",
        routeSteps =
          listOf(
            RouteStep("Take Sector 18 South Ramp onto Civic Parkway", "1.6 km"),
            RouteStep("Continue straight past Metro Station Square", "1.3 km"),
            RouteStep("Enter Metro General Ambulance & ER Gate B", "0.5 km"),
          ),
        is24x7Emergency = true,
      ),
      Hospital(
        id = "apex_ortho",
        name = "Apex Ortho & Neuro Care",
        shortName = "Apex Ortho & Neuro",
        distanceKm = 4.9,
        etaMinutes = 15,
        rating = 4.8,
        reviewCount = 960,
        specialtyTags = listOf("Orthopedics", "Neurology", "Trauma Surgery"),
        equipmentTags = listOf("Orthopedic Surgery", "3T MRI", "Digital X-Ray"),
        facilities =
          listOf(
            HospitalFacility("Orthopedic Surgery", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("3T MRI", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("Cath Lab", "Not Available", AvailabilityTone.UNAVAILABLE),
          ),
        costBreakdown =
          CostBreakdown(
            facilityFeeMin = 220,
            facilityFeeMax = 410,
            consultationMin = 120,
            consultationMax = 240,
            diagnosticsMin = 180,
            diagnosticsMax = 450,
            treatmentMin = 180,
            treatmentMax = 500,
          ),
        address = "190 Westcrest Spine & Joint Way",
        trafficSummary = "Steady traffic along Westcrest Arterial",
        routeSteps =
          listOf(
            RouteStep("Exit Sector 18 West toward Arterial Ring Road", "2.0 km"),
            RouteStep("Merge onto Westcrest Arterial for 2.4 km", "2.4 km"),
            RouteStep("Turn left into Apex Trauma & Ortho Drop-off", "0.5 km"),
          ),
        is24x7Emergency = true,
      ),
      Hospital(
        id = "citywest_clinic",
        name = "CityWest Community Clinic",
        shortName = "CityWest Clinic",
        distanceKm = 1.1,
        etaMinutes = 4,
        rating = 4.5,
        reviewCount = 615,
        specialtyTags = listOf("General Medicine", "Urgent Care", "Primary Care"),
        equipmentTags = listOf("Urgent Care", "Basic X-Ray", "IV Hydration"),
        facilities =
          listOf(
            HospitalFacility("Urgent Care", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("Basic X-Ray", "Available", AvailabilityTone.AVAILABLE),
            HospitalFacility("ICU", "Not Available", AvailabilityTone.UNAVAILABLE),
          ),
        costBreakdown =
          CostBreakdown(
            facilityFeeMin = 55,
            facilityFeeMax = 120,
            consultationMin = 35,
            consultationMax = 80,
            diagnosticsMin = 30,
            diagnosticsMax = 100,
            treatmentMin = 30,
            treatmentMax = 100,
          ),
        address = "24 Maple Street, CityWest",
        trafficSummary = "Clear local streets (4 mins)",
        routeSteps =
          listOf(
            RouteStep("Walk or drive west on Sector 18 Crossroad", "0.6 km"),
            RouteStep("Turn right onto Maple Street", "0.5 km"),
          ),
        is24x7Emergency = false,
      ),
    )

  val doctors: List<Doctor> =
    listOf(
      Doctor(
        id = "dr_priya_nair",
        name = "Dr. Priya Nair",
        specialty = "Interventional Cardiologist",
        specialtyCategory = "Cardiology",
        hospitalId = "st_jude",
        hospitalName = "St. Jude Heart & Vascular Institute",
        experienceYears = 14,
        dutyLabel = "On Duty - Available Now",
        dutyState = DoctorDutyState.AVAILABLE_NOW,
        visitCount = 4,
        isFollowed = true,
        consultFeeUsd = 60,
        credentials = "MD, DM Cardiology, FACC",
        nextAvailableNote = "Ready for immediate ER & tele-consult",
      ),
      Doctor(
        id = "dr_marcus_vance",
        name = "Dr. Marcus Vance",
        specialty = "Emergency Cardiac Surgeon",
        specialtyCategory = "Cardiology",
        hospitalId = "st_jude",
        hospitalName = "St. Jude Heart & Vascular Institute",
        experienceYears = 17,
        dutyLabel = "On Duty - Cath Bay 2",
        dutyState = DoctorDutyState.ON_DUTY,
        visitCount = 0,
        isFollowed = false,
        consultFeeUsd = 85,
        credentials = "MD, FACS Cardiothoracic",
        nextAvailableNote = "On emergency standby for acute cardiac admissions",
      ),
      Doctor(
        id = "dr_elena_rostova",
        name = "Dr. Elena Rostova",
        specialty = "Internal Medicine & Primary Care",
        specialtyCategory = "General Medicine",
        hospitalId = "metro_general",
        hospitalName = "Metro General Multispecialty Hospital",
        experienceYears = 11,
        dutyLabel = "On Duty - Available Now",
        dutyState = DoctorDutyState.AVAILABLE_NOW,
        visitCount = 7,
        isFollowed = true,
        consultFeeUsd = 40,
        credentials = "MD, FACP Internal Medicine",
        nextAvailableNote = "Immediate urgent fever, infection & hypertension consults",
      ),
      Doctor(
        id = "dr_kenji_takahashi",
        name = "Dr. Kenji Takahashi",
        specialty = "Orthopedic Trauma Surgeon",
        specialtyCategory = "Orthopedics",
        hospitalId = "apex_ortho",
        hospitalName = "Apex Ortho & Neuro Care",
        experienceYears = 13,
        dutyLabel = "In Surgery - Free in 15m",
        dutyState = DoctorDutyState.AVAILABLE_SOON,
        visitCount = 2,
        isFollowed = false,
        consultFeeUsd = 65,
        credentials = "MS Ortho, AO Trauma Fellow",
        nextAvailableNote = "Trauma OR wrap-up in 15 mins; X-ray pre-order ready",
      ),
      Doctor(
        id = "dr_sarah_jenkins",
        name = "Dr. Sarah Jenkins",
        specialty = "Neurologist",
        specialtyCategory = "Neurology",
        hospitalId = "metro_general",
        hospitalName = "Metro General Multispecialty Hospital",
        experienceYears = 12,
        dutyLabel = "On Duty - Available Now",
        dutyState = DoctorDutyState.AVAILABLE_NOW,
        visitCount = 0,
        isFollowed = true,
        consultFeeUsd = 70,
        credentials = "MD, FAAN Vascular Neurology",
        nextAvailableNote = "Stroke & acute migraine unit active",
      ),
      Doctor(
        id = "dr_arjun_mehta",
        name = "Dr. Arjun Mehta",
        specialty = "General Physician",
        specialtyCategory = "General Medicine",
        hospitalId = "citywest_clinic",
        hospitalName = "CityWest Community Clinic",
        experienceYears = 8,
        dutyLabel = "On Duty - Available Now",
        dutyState = DoctorDutyState.AVAILABLE_NOW,
        visitCount = 1,
        isFollowed = false,
        consultFeeUsd = 25,
        credentials = "MBBS, MRCGP Family Medicine",
        nextAvailableNote = "Walk-in & rapid urgent care slots open",
      ),
    )

  val initialRecoveryPlan =
    RecoveryPlan(
      conditionTitle = "Post-Angioplasty & Hypertension Management",
      dischargeSummary =
        "Clinician-approved post-catheterization recovery protocol. Follow daily medication timing strictly and report any chest tightness or access-site swelling immediately.",
      prescribedBy = "Dr. Priya Nair",
      dischargeDateLabel = "Discharged 5 days ago",
      medications =
        listOf(
          MedicationItem(
            id = "med_clopidogrel",
            name = "Clopidogrel 75mg",
            dosage = "1 tablet",
            timeSlot = TimeSlot.MORNING,
            scheduledTime = "8:00 AM",
            mealRule = "With breakfast",
            isTaken = true,
          ),
          MedicationItem(
            id = "med_metoprolol_am",
            name = "Metoprolol 25mg",
            dosage = "1 tablet",
            timeSlot = TimeSlot.MORNING,
            scheduledTime = "8:00 AM",
            mealRule = "With breakfast",
            isTaken = true,
          ),
          MedicationItem(
            id = "med_metoprolol_pm",
            name = "Metoprolol 25mg",
            dosage = "1 tablet",
            timeSlot = TimeSlot.NIGHT,
            scheduledTime = "8:00 PM",
            mealRule = "After evening meal",
            isTaken = false,
          ),
          MedicationItem(
            id = "med_atorvastatin",
            name = "Atorvastatin 20mg",
            dosage = "1 tablet",
            timeSlot = TimeSlot.NIGHT,
            scheduledTime = "9:00 PM",
            mealRule = "After dinner",
            isTaken = false,
          ),
        ),
      instructions =
        listOf(
          CareInstruction(
            id = "inst_lifting",
            category = "Post-Op Precaution",
            title = "Activity & Lifting Restriction",
            details =
              "Keep radial/femoral puncture site clean and dry. Avoid pushing, pulling, or heavy lifting while arterial healing completes.",
            restrictionNote = "No lifting > 5 kg or steep stairs for 2 weeks",
            prescribedBy = "Dr. Priya Nair",
            prescribedDate = "5 days ago",
          ),
          CareInstruction(
            id = "inst_diet",
            category = "Clinician Diet Plan",
            title = "Low-Sodium DASH Heart Diet",
            details =
              "Prioritize leafy greens, whole grains, lean poultry/fish, and potassium-rich fruits. Avoid processed snacks and canned soups.",
            restrictionNote = "Strict sodium cap: < 1,500 mg/day",
            prescribedBy = "Dr. Priya Nair",
            prescribedDate = "5 days ago",
          ),
          CareInstruction(
            id = "inst_activity",
            category = "Physical Activity Plan",
            title = "Graduated Flat-Surface Walking",
            details =
              "Perform calm, conversational-pace walks on level indoor or park paths. Stop immediately if dizziness or chest pressure occurs.",
            restrictionNote = "15-minute slow flat-surface walk twice daily",
            prescribedBy = "Dr. Priya Nair",
            prescribedDate = "5 days ago",
          ),
        ),
      dietRules =
        listOf(
          "Low-sodium DASH diet (<1,500 mg sodium/day)",
          "Hydrate evenly (1.5L–2.0L water unless otherwise directed)",
          "Zero added table salt or high-sodium sauces",
        ),
      activityChecklist =
        listOf(
          ActivityChecklistItem(
            id = "act_walk_am",
            title = "Morning 15-min flat-surface walk",
            subtitle = "Slow steady pace; monitor breathing comfort",
            isCompleted = true,
          ),
          ActivityChecklistItem(
            id = "act_bp_check",
            title = "Log resting blood pressure & pulse",
            subtitle = "Sit quietly 5 mins prior to cuff reading",
            isCompleted = false,
          ),
          ActivityChecklistItem(
            id = "act_walk_pm",
            title = "Evening 15-min flat-surface walk",
            subtitle = "Avoid hills, steep stairs, or lifting > 5 kg",
            isCompleted = false,
          ),
        ),
    )
}
