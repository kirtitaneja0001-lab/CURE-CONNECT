package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ManageSearch
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.Doctor
import com.example.model.PlanTier
import com.example.ui.components.DoctorCard
import com.example.ui.components.PlusUpgradePreviewCard
import com.example.viewmodel.CarePulseUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MyDoctorsScreen(
  uiState: CarePulseUiState,
  onUpgradeToPlus: () -> Unit,
  onTogglePersonalizationConsent: (Boolean) -> Unit,
  onToggleFollowDoctor: (String) -> Unit,
  onSelectSpecialtyFilter: (String) -> Unit,
  onSelectHospitalFilter: (String) -> Unit,
  onStartTeleConsult: (Doctor) -> Unit,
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
            featureTitle = "Personalised Doctor Hub",
            featureDescription =
              "Unlock your personal care network ranked by visit history, quick-access followed specialists, and hospital-filtered specialist discovery.",
            highlights =
              listOf(
                "Frequently Visited Doctors ranked automatically with privacy consent",
                "Instant Follow / Following sync across hospitals & tele-consults",
                "Directory filterable by medical specialty and affiliated hospital",
              ),
            onUpgradeToPlus = onUpgradeToPlus,
          )
        }
      }
      return@Box
    }

    val frequentlyVisited =
      uiState.doctors.filter { it.visitCount > 0 }.sortedByDescending { it.visitCount }
    val followedDoctors = uiState.doctors.filter { it.isFollowed }

    val specialties = listOf("All", "Cardiology", "Neurology", "Orthopedics", "General Medicine")
    val hospitalOptions = listOf("All") + uiState.hospitals.map { it.shortName }

    val discoverDoctors =
      uiState.doctors.filter { doc ->
        val outsideLists = doc.visitCount == 0 && !doc.isFollowed
        val hasActiveFilter =
          uiState.discoverSpecialtyFilter != "All" || uiState.discoverHospitalFilter != "All"
        val matchesBase = if (hasActiveFilter) true else outsideLists
        val matchesSpecialty =
          uiState.discoverSpecialtyFilter == "All" ||
            doc.specialtyCategory.equals(uiState.discoverSpecialtyFilter, ignoreCase = true)
        val matchesHospital =
          uiState.discoverHospitalFilter == "All" ||
            doc.hospitalName.contains(uiState.discoverHospitalFilter, ignoreCase = true)
        matchesBase && matchesSpecialty && matchesHospital
      }

    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Personalization Consent Toggle Card
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Personalization Consent",
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "Rank frequently visited doctors using your visit history",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
              checked = uiState.userProfile.personalizationConsent,
              onCheckedChange = onTogglePersonalizationConsent,
              modifier = Modifier.testTag("personalization_consent_switch"),
            )
          }
        }
      }

      // 2.1 Frequently Visited Doctors
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Frequently Visited Doctors",
            style = MaterialTheme.typography.titleLarge,
          )
        }
      }

      if (!uiState.userProfile.personalizationConsent) {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text =
                "Visit-history ranking is paused because Personalization Consent is turned off. Enable the toggle above to view your most-visited specialists.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      } else {
        items(frequentlyVisited, key = { "visited_${it.id}" }) { doctor ->
          DoctorCard(
            doctor = doctor,
            onToggleFollow = { onToggleFollowDoctor(doctor.id) },
            primaryActionLabel = "Consult ($${doctor.consultFeeUsd})",
            onPrimaryAction = { onStartTeleConsult(doctor) },
          )
        }
      }

      // 2.2 Followed Doctors
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Followed Doctors (${followedDoctors.size})",
            style = MaterialTheme.typography.titleLarge,
          )
        }
      }

      if (followedDoctors.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "You are not following any doctors yet. Tap Follow on any specialist profile to pin them here.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      } else {
        items(followedDoctors, key = { "followed_${it.id}" }) { doctor ->
          DoctorCard(
            doctor = doctor,
            onToggleFollow = { onToggleFollowDoctor(doctor.id) },
            primaryActionLabel = "Consult ($${doctor.consultFeeUsd})",
            onPrimaryAction = { onStartTeleConsult(doctor) },
          )
        }
      }

      // 2.3 Discover Other Doctors
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.ManageSearch,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Discover Other Doctors",
              style = MaterialTheme.typography.titleLarge,
            )
          }
          Text(
            text = "Filter by specialty or hospital",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            specialties.forEach { specialty ->
              FilterChip(
                selected = uiState.discoverSpecialtyFilter == specialty,
                onClick = { onSelectSpecialtyFilter(specialty) },
                label = { Text(specialty, style = MaterialTheme.typography.labelMedium) },
              )
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            hospitalOptions.forEach { hosp ->
              FilterChip(
                selected = uiState.discoverHospitalFilter == hosp,
                onClick = { onSelectHospitalFilter(hosp) },
                label = { Text(hosp, style = MaterialTheme.typography.labelMedium) },
              )
            }
          }
        }
      }

      if (discoverDoctors.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "No additional doctors match the selected specialty and hospital filters.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(14.dp),
            )
          }
        }
      } else {
        items(discoverDoctors, key = { "discover_${it.id}" }) { doctor ->
          DoctorCard(
            doctor = doctor,
            onToggleFollow = { onToggleFollowDoctor(doctor.id) },
            primaryActionLabel = "Consult ($${doctor.consultFeeUsd})",
            onPrimaryAction = { onStartTeleConsult(doctor) },
          )
        }
      }
    }
  }
}
