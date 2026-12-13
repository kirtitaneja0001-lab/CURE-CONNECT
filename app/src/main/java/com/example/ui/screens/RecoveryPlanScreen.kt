package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CareInstruction
import com.example.model.MedicationItem
import com.example.model.TimeSlot
import com.example.ui.components.PlusUpgradePreviewCard
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.ClinicalTealDark
import com.example.ui.theme.EmeraldAvailable
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.viewmodel.CarePulseUiState

@Composable
fun RecoveryPlanScreen(
  uiState: CarePulseUiState,
  onUpgradeToPlus: () -> Unit,
  onToggleMedicationTaken: (String) -> Unit,
  onToggleActivityCompleted: (String) -> Unit,
  onTriggerReminder: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    if (!uiState.isPlus) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
      ) {
        item {
          PlusUpgradePreviewCard(
            featureTitle = "Post-Treatment Care & Medication Hub",
            featureDescription =
              "Stay on track after discharge with clinician-authored recovery instructions, interactive medication timelines, and daily diet & exercise adherence.",
            highlights =
              listOf(
                "Doctor-authored precautions, lifting restrictions & DASH diet rules",
                "Morning / Afternoon / Night medication checklist with reminders",
                "Unified Recovery Hub tracking daily adherence progress",
              ),
            onUpgradeToPlus = onUpgradeToPlus,
          )
        }
      }
      return@Box
    }

    val plan = uiState.recoveryPlan
    val totalTasks = plan.medications.size + plan.activityChecklist.size
    val completedTasks =
      plan.medications.count { it.isTaken } + plan.activityChecklist.count { it.isCompleted }
    val adherenceFraction = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
    val adherencePercent = (adherenceFraction * 100).toInt()

    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 3.3 Unified Recovery Hub Header Card
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_recovery_banner),
                contentDescription = "Cardiac recovery and walking wellness banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(Color.Transparent, ClinicalTealDark.copy(alpha = 0.88f))
                      )
                    )
              )
              Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = EmeraldSoft,
                ) {
                  Text(
                    text = "CLINICIAN-VERIFIED RECOVERY PLAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldDeep,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = plan.conditionTitle,
                  style = MaterialTheme.typography.titleLarge,
                  color = Color.White,
                )
              }
            }

            Column(
              modifier = Modifier.padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.VerifiedUser,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Authored by ${plan.prescribedBy} · ${plan.dischargeDateLabel}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.primary,
                )
              }

              Text(
                text = plan.dischargeSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )

              // Adherence Progress Bar
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = "Today's Recovery Adherence",
                      style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                      text = "$adherencePercent% ($completedTasks/$totalTasks)",
                      style = MaterialTheme.typography.labelLarge,
                      color = EmeraldDeep,
                    )
                  }
                  LinearProgressIndicator(
                    progress = { adherenceFraction },
                    color = EmeraldAvailable,
                    trackColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(6.dp)),
                  )
                }
              }
            }
          }
        }
      }

      // 3.2 Medication Schedule & Reminders
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Medication,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Medication Timeline",
              style = MaterialTheme.typography.titleLarge,
            )
          }

          OutlinedButton(
            onClick = onTriggerReminder,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("trigger_med_reminder"),
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsActive,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Test Reminder", style = MaterialTheme.typography.labelMedium)
          }
        }
      }

      val groupedMeds = TimeSlot.entries.mapNotNull { slot ->
        val slotMeds = plan.medications.filter { it.timeSlot == slot }
        if (slotMeds.isEmpty() && slot == TimeSlot.AFTERNOON) slot to emptyList()
        else slot to slotMeds
      }

      items(groupedMeds, key = { it.first.name }) { (slot, meds) ->
        MedicationSlotCard(
          slot = slot,
          meds = meds,
          onToggleTaken = onToggleMedicationTaken,
        )
      }

      // 3.1 Personalised Care Instructions
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.MedicalInformation,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Clinician Care Instructions",
            style = MaterialTheme.typography.titleLarge,
          )
        }
      }

      items(plan.instructions, key = { it.id }) { instruction ->
        CareInstructionCard(instruction = instruction)
      }

      // Diet Rules + Activity Checklist
      item {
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
                imageVector = Icons.Filled.Restaurant,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Prescribed Diet Rules (${plan.prescribedBy})",
                style = MaterialTheme.typography.titleMedium,
              )
            }
            plan.dietRules.forEach { rule ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.CheckCircle,
                  contentDescription = null,
                  tint = EmeraldAvailable,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = rule,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.DirectionsWalk,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Daily Physical Activity Checklist",
                style = MaterialTheme.typography.titleMedium,
              )
            }
            plan.activityChecklist.forEach { item ->
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleActivityCompleted(item.id) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Checkbox(
                  checked = item.isCompleted,
                  onCheckedChange = { onToggleActivityCompleted(item.id) },
                )
                Column {
                  Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textDecoration =
                      if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                  )
                  Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MedicationSlotCard(
  slot: TimeSlot,
  meds: List<MedicationItem>,
  onToggleTaken: (String) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.Schedule,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = slot.label,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      if (meds.isEmpty()) {
        Text(
          text = "No afternoon medications scheduled — maintain steady hydration.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        meds.forEach { med ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color =
              if (med.isTaken) EmeraldSoft.copy(alpha = 0.45f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onToggleTaken(med.id) },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(
                checked = med.isTaken,
                onCheckedChange = { onToggleTaken(med.id) },
                modifier = Modifier.testTag("med_checkbox_${med.id}"),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "${med.name} · ${med.dosage}",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  textDecoration =
                    if (med.isTaken) TextDecoration.LineThrough else TextDecoration.None,
                )
                Text(
                  text = "${med.scheduledTime} · ${med.mealRule}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (med.isTaken) EmeraldSoft else AmberSoft,
              ) {
                Text(
                  text = if (med.isTaken) "Taken" else "Due",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (med.isTaken) EmeraldDeep else AmberDeep,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CareInstructionCard(instruction: CareInstruction) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = instruction.category.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = "${instruction.prescribedBy} · ${instruction.prescribedDate}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = instruction.title,
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = instruction.details,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (instruction.restrictionNote != null) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = AmberSoft,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Key Precaution: ${instruction.restrictionNote}",
            style = MaterialTheme.typography.labelMedium,
            color = AmberDeep,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }
    }
  }
}
