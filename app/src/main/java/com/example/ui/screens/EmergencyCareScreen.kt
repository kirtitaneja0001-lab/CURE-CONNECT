package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoSeedData
import com.example.model.AvailabilityTone
import com.example.model.Hospital
import com.example.model.MainTab
import com.example.model.TriageAssessment
import com.example.ui.components.FacilityBadge
import com.example.ui.components.SimulatedAiNoticeBanner
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.ClinicalTealDark
import com.example.ui.theme.CrimsonEmergency
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.PlusGold
import com.example.viewmodel.CarePulseUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmergencyCareScreen(
  uiState: CarePulseUiState,
  onSymptomInputChange: (String) -> Unit,
  onSubmitQuery: (String) -> Unit,
  onClearAssessment: () -> Unit,
  onToggleCompareMode: () -> Unit,
  onSelectHospital: (String) -> Unit,
  onQuickNavigateTab: (MainTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val assessment = uiState.currentAssessment
  val hospitals = uiState.rankedHospitals

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Bright White Portal Quick-Access Bar
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickPortalTile(
            icon = Icons.Filled.Favorite,
            title = "My Doctors",
            subtitle = "${uiState.doctors.count { it.isFollowed }} followed",
            onClick = { onQuickNavigateTab(MainTab.MY_DOCTORS) },
            modifier = Modifier.weight(1f),
          )
          QuickPortalTile(
            icon = Icons.Filled.Healing,
            title = "Recovery",
            subtitle = "Daily meds",
            onClick = { onQuickNavigateTab(MainTab.RECOVERY) },
            modifier = Modifier.weight(1f),
          )
          QuickPortalTile(
            icon = Icons.Filled.Call,
            title = "Tele-Consult",
            subtitle = if (uiState.isPlus) "Priority live" else "From $25",
            onClick = { onQuickNavigateTab(MainTab.TELE_CONSULT) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Hero banner + Simulated Triage Notice
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Column {
            Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
              Image(
                painter = painterResource(id = R.drawable.img_triage_hero),
                contentDescription = "Clinical triage and hospital discovery illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier =
                  Modifier.fillMaxSize()
                    .background(
                      Brush.verticalGradient(
                        listOf(
                          Color.Transparent,
                          ClinicalTealDark.copy(alpha = 0.86f),
                        )
                      )
                    )
              )
              Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
              ) {
                Text(
                  text = "AI Emergency & Hospital Triage",
                  style = MaterialTheme.typography.titleLarge,
                  color = Color.White,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "Simulated GPS: ${uiState.userProfile.location}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                  )
                }
              }
            }

            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              SimulatedAiNoticeBanner(
                isOnDeviceEngine = uiState.currentAssessment?.isSimulatedFallback ?: true,
              )

              // Conversational Triage Bubbles
              uiState.triageMessages.takeLast(4).forEach { msg ->
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color =
                    if (msg.isUser) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                      text = msg.timestampLabel,
                      style = MaterialTheme.typography.labelSmall,
                      color =
                        if (msg.isUser) Color.White.copy(alpha = 0.8f)
                        else MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = msg.text,
                      style = MaterialTheme.typography.bodyMedium,
                      color =
                        if (msg.isUser) Color.White
                        else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              // Quick-Tap Symptom Chips
              Text(
                text = "Quick-tap symptom test scenarios:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                DemoSeedData.quickSymptomChips.forEachIndexed { index, chip ->
                  AssistChip(
                    onClick = { onSubmitQuery(chip) },
                    label = {
                      Text(
                        text = chip,
                        style = MaterialTheme.typography.labelMedium,
                      )
                    },
                    colors =
                      AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      ),
                    modifier = Modifier.testTag("symptom_chip_$index"),
                  )
                }
              }

              // Input bar
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedTextField(
                  value = uiState.symptomInput,
                  onValueChange = onSymptomInputChange,
                  placeholder = {
                    Text("Describe symptoms or care needed...")
                  },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                  keyboardActions =
                    KeyboardActions(onSend = { onSubmitQuery(uiState.symptomInput) }),
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.weight(1f).testTag("symptom_input_field"),
                )

                Button(
                  onClick = { onSubmitQuery(uiState.symptomInput) },
                  enabled = uiState.symptomInput.isNotBlank() && !uiState.isAssessing,
                  shape = RoundedCornerShape(14.dp),
                  contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("send_symptom_button"),
                ) {
                  if (uiState.isAssessing) {
                    CircularProgressIndicator(
                      modifier = Modifier.size(18.dp),
                      strokeWidth = 2.dp,
                      color = Color.White,
                    )
                  } else {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.Send,
                      contentDescription = "Analyze symptoms",
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Real-time Red Flag Emergency Banner
      if (assessment != null && assessment.isRedFlag) {
        item {
          RedFlagEmergencyBanner(assessment = assessment)
        }
      }

      // AI Facility Match Summary + Compare Toggle
      if (assessment != null) {
        item {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
              ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Specialty Match: ${assessment.detectedSpecialty}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                  Text(
                    text =
                      "Required Equipment: ${assessment.requiredEquipment.joinToString(" · ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }

                IconButton(
                  onClick = onClearAssessment,
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Reset triage filter",
                  )
                }
              }
            }
          }
        }
      }

      // Section Header + Side-by-Side Comparison Toggle
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text =
                if (assessment != null) "Ranked Hospitals for ${assessment.detectedSpecialty}"
                else "Nearby Hospitals & Urgent Facilities",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "${hospitals.size} facilities · Live equipment & bed status",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          OutlinedButton(
            onClick = onToggleCompareMode,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_compare_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.CompareArrows,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (uiState.compareMode) "Hide Compare" else "Compare Top 2",
              style = MaterialTheme.typography.labelMedium,
            )
          }
        }
      }

      // Side-by-Side Comparison Card
      item {
        AnimatedVisibility(visible = uiState.compareMode && hospitals.size >= 2) {
          HospitalSideBySideComparisonCard(
            left = hospitals[0],
            right = hospitals[1],
            onSelectHospital = onSelectHospital,
          )
        }
      }

      // Hospital Cards
      items(hospitals, key = { it.id }) { hospital ->
        val matchReason = assessment?.matchReasons?.get(hospital.id)
        val isTopMatch = assessment?.rankedHospitalIds?.firstOrNull() == hospital.id
        HospitalRecommendationCard(
          hospital = hospital,
          matchReason = matchReason,
          isTopMatch = isTopMatch,
          onSelect = { onSelectHospital(hospital.id) },
        )
      }
    }
  }
}

@Composable
private fun RedFlagEmergencyBanner(assessment: TriageAssessment) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = CrimsonEmergency),
    modifier = Modifier.fillMaxWidth().testTag("red_flag_emergency_banner"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.Warning,
          contentDescription = "Emergency Alert",
          tint = Color.White,
          modifier = Modifier.size(26.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = assessment.redFlagHeadline ?: "IMMEDIATE EMERGENCY — CALL 911 / 112",
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
        )
      }
      Text(
        text = assessment.redFlagGuidance.orEmpty(),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.95f),
      )
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.16f),
      ) {
        Text(
          text = "PRIORITY ACTION: Call 911 / 112 now, or select the #1 ranked emergency hospital below to send an advance arrival alert.",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        )
      }
    }
  }
}

@Composable
private fun HospitalSideBySideComparisonCard(
  left: Hospital,
  right: Hospital,
  onSelectHospital: (String) -> Unit,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        text = "Side-by-Side Comparison (Top 2 Ranked)",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ComparisonColumn(
          hospital = left,
          badge = "#1 Match",
          onSelect = { onSelectHospital(left.id) },
          modifier = Modifier.weight(1f),
        )
        ComparisonColumn(
          hospital = right,
          badge = "#2 Option",
          onSelect = { onSelectHospital(right.id) },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun ComparisonColumn(
  hospital: Hospital,
  badge: String,
  onSelect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
      Text(
        text = hospital.shortName,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
      )
      Text(
        text = "${hospital.distanceKm} km · ${hospital.etaMinutes} min ETA",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "Rating: ${hospital.rating} ★",
        style = MaterialTheme.typography.bodySmall,
        color = PlusGold,
        fontWeight = FontWeight.SemiBold,
      )
      HorizontalDivider()
      hospital.facilities.forEach { fac ->
        val color =
          when (fac.tone) {
            AvailabilityTone.AVAILABLE -> EmeraldDeep
            AvailabilityTone.BUSY -> AmberDeep
            AvailabilityTone.UNAVAILABLE -> MaterialTheme.colorScheme.onSurfaceVariant
          }
        Text(
          text = "• ${fac.name}: ${fac.statusText}",
          style = MaterialTheme.typography.labelSmall,
          color = color,
        )
      }
      HorizontalDivider()
      Text(
        text = "Est: $${hospital.costBreakdown.totalMin} – $${hospital.costBreakdown.totalMax}",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Bold,
      )
      Button(
        onClick = onSelect,
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("Select", style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HospitalRecommendationCard(
  hospital: Hospital,
  matchReason: String?,
  isTopMatch: Boolean,
  onSelect: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (isTopMatch) 1.5.dp else 1.dp,
        color =
          if (isTopMatch) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline,
      ),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onSelect)
        .testTag("hospital_card_${hospital.id}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          if (isTopMatch) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = "RECOMMENDED BEST MATCH",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
          }
          Text(
            text = hospital.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "${hospital.distanceKm} km · ${hospital.etaMinutes} mins away",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = PlusGold,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(2.dp))
              Text(
                text = "${hospital.rating} (${hospital.reviewCount})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      if (matchReason != null) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = matchReason,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        hospital.facilities.forEach { facility ->
          FacilityBadge(facility = facility)
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "Estimated Total Cost",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "$${hospital.costBreakdown.totalMin} – $${hospital.costBreakdown.totalMax}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Button(
          onClick = onSelect,
          shape = RoundedCornerShape(12.dp),
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("select_hospital_${hospital.id}"),
        ) {
          Icon(
            imageVector = Icons.Filled.LocalHospital,
            contentDescription = null,
            modifier = Modifier.size(17.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Select Hospital")
        }
      }
    }
  }
}

@Composable
private fun QuickPortalTile(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(34.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
      )
    }
  }
}
