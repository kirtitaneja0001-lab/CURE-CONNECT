package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Doctor
import com.example.model.Hospital
import com.example.model.PreArrivalStage
import com.example.ui.components.DoctorCard
import com.example.ui.components.FacilityBadge
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.ClinicalSky
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.EmeraldAvailable
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.viewmodel.CarePulseUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HospitalDetailScreen(
  hospital: Hospital,
  uiState: CarePulseUiState,
  onBack: () -> Unit,
  onToggleFollowDoctor: (String) -> Unit,
  onStartTeleConsult: (Doctor) -> Unit,
  onSelectPreArrivalDoctor: (String) -> Unit,
  onConsentChange: (Boolean) -> Unit,
  onSendPreArrivalAlert: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val hospitalDoctors = uiState.doctors.filter { it.hospitalId == hospital.id }
  val detectedSpecialty = uiState.currentAssessment?.detectedSpecialty
  val selectedNotifyDoctor =
    hospitalDoctors.find { it.id == uiState.selectedPreArrivalDoctorId }
      ?: hospitalDoctors.firstOrNull()

  Column(modifier = modifier.fillMaxSize()) {
    // Pinned summary bar of selected hospital facilities & estimated cost
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      shadowElevation = 2.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("hospital_detail_back"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to hospitals",
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = hospital.name,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${hospital.distanceKm} km · ${hospital.etaMinutes} min ETA · Est. $${hospital.costBreakdown.totalMin}–$${hospital.costBreakdown.totalMax}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
          modifier = Modifier.padding(start = 8.dp),
        ) {
          hospital.facilities.forEach { FacilityBadge(it) }
        }
      }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // 1.3 & 1.4 Specialist Availability at Hospital
        item {
          Text(
            text = "On-Site Specialists & Match Score",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }

        items(hospitalDoctors, key = { it.id }) { doctor ->
          val matchPercent =
            when {
              detectedSpecialty == null -> "92% Care Match"
              doctor.specialtyCategory.equals(detectedSpecialty, ignoreCase = true) ->
                "98% Condition Match"
              else -> "84% Support Match"
            }
          DoctorCard(
            doctor = doctor,
            matchScoreLabel = matchPercent,
            onToggleFollow = { onToggleFollowDoctor(doctor.id) },
            primaryActionLabel = "Call ($${doctor.consultFeeUsd})",
            onPrimaryAction = { onStartTeleConsult(doctor) },
          )
        }

        // 1.5 Interactive Simulated Map / Route Card
        item {
          SimulatedRouteMapCard(hospital = hospital, userLocation = uiState.userProfile.location)
        }

        // 1.6 Advance Doctor Notification (With Consent)
        item {
          AdvanceDoctorNotificationCard(
            hospital = hospital,
            doctors = hospitalDoctors,
            selectedDoctor = selectedNotifyDoctor,
            reportedSymptoms = uiState.currentAssessment?.query ?: "General emergency evaluation",
            consentChecked = uiState.preArrivalConsentChecked,
            stage = uiState.preArrivalStage,
            onSelectDoctor = onSelectPreArrivalDoctor,
            onConsentChange = onConsentChange,
            onSendAlert = onSendPreArrivalAlert,
          )
        }

        // 1.7 Itemized Estimated Cost Breakdown
        item {
          ItemizedCostEstimatorCard(hospital = hospital)
        }
      }
    }
  }
}

@Composable
private fun SimulatedRouteMapCard(
  hospital: Hospital,
  userLocation: String,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Route,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Fastest Route & Traffic ETA",
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = EmeraldSoft,
        ) {
          Text(
            text = "${hospital.etaMinutes} min · ${hospital.distanceKm} km",
            style = MaterialTheme.typography.labelMedium,
            color = EmeraldDeep,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // Stylized interactive route map canvas
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(155.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFE9F3F6)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Stylized city grid streets
          val gridColor = Color(0xFFD0E2E8)
          for (i in 1..4) {
            val y = h * i / 5f
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 3f)
          }
          for (j in 1..5) {
            val x = w * j / 6f
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 3f)
          }

          // Shortest route path
          val start = Offset(w * 0.14f, h * 0.74f)
          val bend1 = Offset(w * 0.42f, h * 0.74f)
          val bend2 = Offset(w * 0.42f, h * 0.30f)
          val end = Offset(w * 0.85f, h * 0.30f)

          val routePath =
            Path().apply {
              moveTo(start.x, start.y)
              lineTo(bend1.x, bend1.y)
              lineTo(bend2.x, bend2.y)
              lineTo(end.x, end.y)
            }

          drawPath(
            path = routePath,
            color = ClinicalTeal.copy(alpha = 0.25f),
            style = Stroke(width = 16f, cap = StrokeCap.Round),
          )
          drawPath(
            path = routePath,
            color = ClinicalTeal,
            style =
              Stroke(
                width = 7f,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f),
              ),
          )

          // User origin pin
          drawCircle(color = Color.White, radius = 16f, center = start)
          drawCircle(color = ClinicalSky, radius = 10f, center = start)

          // Hospital destination pin
          drawCircle(color = Color.White, radius = 18f, center = end)
          drawCircle(color = EmeraldAvailable, radius = 12f, center = end)
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color.White.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
        ) {
          Text(
            text = "You: $userLocation",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF0F172A),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = EmeraldDeep,
          modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
        ) {
          Text(
            text = hospital.shortName,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.DirectionsCar,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "${hospital.trafficSummary} · ${hospital.address}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        hospital.routeSteps.forEachIndexed { idx, step ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "${idx + 1}. ${step.instruction}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = step.distanceLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AdvanceDoctorNotificationCard(
  hospital: Hospital,
  doctors: List<Doctor>,
  selectedDoctor: Doctor?,
  reportedSymptoms: String,
  consentChecked: Boolean,
  stage: PreArrivalStage,
  onSelectDoctor: (String) -> Unit,
  onConsentChange: (Boolean) -> Unit,
  onSendAlert: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.NotificationsActive,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Advance ER & Doctor Notification",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Text(
        text = "Alert ${hospital.shortName} ahead of arrival with your symptoms ($reportedSymptoms) and ${hospital.etaMinutes}-min ETA.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (doctors.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Select receiving specialist:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          doctors.forEach { doc ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .clickable { onSelectDoctor(doc.id) }
                  .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(
                selected = selectedDoctor?.id == doc.id,
                onClick = { onSelectDoctor(doc.id) },
              )
              Column {
                Text(
                  text = doc.name,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  text = "${doc.specialty} · ${doc.dutyLabel}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }

      // Explicit Consent Checkbox
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .clickable { onConsentChange(!consentChecked) }
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Checkbox(
          checked = consentChecked,
          onCheckedChange = onConsentChange,
          modifier = Modifier.testTag("pre_arrival_consent_checkbox"),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "I consent to share my reported symptoms and ETA with the selected medical team",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Button(
        onClick = onSendAlert,
        enabled = consentChecked && stage == PreArrivalStage.IDLE,
        shape = RoundedCornerShape(12.dp),
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("send_pre_arrival_alert_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.NotificationsActive,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            if (stage == PreArrivalStage.IDLE) "Alert Hospital & Doctor I'm On My Way"
            else "Pre-Arrival Alert Active",
        )
      }

      // Live Status Tracker
      if (stage != PreArrivalStage.IDLE) {
        val docName = selectedDoctor?.name ?: "On-Duty Specialist"
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = EmeraldSoft.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, EmeraldAvailable.copy(alpha = 0.4f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Live Pre-Arrival Status Tracker",
              style = MaterialTheme.typography.labelLarge,
              color = EmeraldDeep,
            )
            TrackerStepRow(
              stepNumber = 1,
              label = "Pre-Arrival Alert Sent (${hospital.etaMinutes} min ETA)",
              isReached = stage.stepIndex >= 1,
            )
            TrackerStepRow(
              stepNumber = 2,
              label = "Acknowledged by ER & $docName",
              isReached = stage.stepIndex >= 2,
            )
            TrackerStepRow(
              stepNumber = 3,
              label = "Bay 4 Assigned & Clinical Team Ready",
              isReached = stage.stepIndex >= 3,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TrackerStepRow(
  stepNumber: Int,
  label: String,
  isReached: Boolean,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Surface(
      shape = CircleShape,
      color =
        if (isReached) EmeraldAvailable
        else MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.size(22.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        if (isReached) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(15.dp),
          )
        } else {
          Text(
            text = stepNumber.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
    Spacer(modifier = Modifier.width(10.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = if (isReached) FontWeight.SemiBold else FontWeight.Normal,
      color =
        if (isReached) EmeraldDeep else MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun ItemizedCostEstimatorCard(hospital: Hospital) {
  val cost = hospital.costBreakdown
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.ReceiptLong,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Estimated Cost Breakdown",
          style = MaterialTheme.typography.titleMedium,
        )
      }

      CostLineRow("Hospital / ER Facility Fee", "$${cost.facilityFeeMin} – $${cost.facilityFeeMax}")
      CostLineRow("Specialist Consultation", "$${cost.consultationMin} – $${cost.consultationMax}")
      CostLineRow("Diagnostic Tests & Labs", "$${cost.diagnosticsMin} – $${cost.diagnosticsMax}")
      CostLineRow("Est. Procedure / Treatment", "$${cost.treatmentMin} – $${cost.treatmentMax}")

      HorizontalDivider()

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Total Estimated Range",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "$${cost.totalMin} – $${cost.totalMax}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = AmberSoft,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = AmberDeep,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Estimate Only: Final hospital bill may vary based on clinical findings.",
            style = MaterialTheme.typography.labelMedium,
            color = AmberDeep,
          )
        }
      }
    }
  }
}

@Composable
private fun CostLineRow(label: String, amountRange: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = amountRange,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
