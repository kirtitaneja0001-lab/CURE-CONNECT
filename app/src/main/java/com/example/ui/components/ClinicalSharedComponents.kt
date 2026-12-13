package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AvailabilityTone
import com.example.model.Doctor
import com.example.model.DoctorDutyState
import com.example.model.HospitalFacility
import com.example.model.PlanTier
import com.example.model.UserProfile
import com.example.ui.theme.AmberBusy
import com.example.ui.theme.AmberDeep
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.ClinicalTealDark
import com.example.ui.theme.CrimsonEmergency
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.EmeraldAvailable
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PlusGold
import com.example.ui.theme.PlusGoldSoft

@Composable
fun CarePulseTopHeader(
  userProfile: UserProfile,
  onPlanChange: (PlanTier) -> Unit,
  onSosClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
    shadowElevation = 3.dp,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                  Brush.linearGradient(listOf(ClinicalTeal, ClinicalTealDark))
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.MedicalServices,
              contentDescription = "Cure Connect Logo",
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Cure Connect",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
            Text(
              text = "${userProfile.name}, ${userProfile.age} · ${userProfile.location}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Button(
          onClick = onSosClick,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = CrimsonEmergency,
              contentColor = Color.White,
            ),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("header_sos_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = "Emergency SOS",
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "SOS",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // Plan Tier Toggle Row (Free / Core vs Plus Member)
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Membership Tier",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(modifier = Modifier.padding(3.dp)) {
            PlanTierChip(
              label = "Free / Core",
              selected = userProfile.planTier == PlanTier.CORE,
              isPlusStyle = false,
              onClick = { onPlanChange(PlanTier.CORE) },
              modifier = Modifier.testTag("plan_toggle_core"),
            )
            Spacer(modifier = Modifier.width(4.dp))
            PlanTierChip(
              label = "Plus Member",
              selected = userProfile.planTier == PlanTier.PLUS,
              isPlusStyle = true,
              onClick = { onPlanChange(PlanTier.PLUS) },
              modifier = Modifier.testTag("plan_toggle_plus"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PlanTierChip(
  label: String,
  selected: Boolean,
  isPlusStyle: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg =
    when {
      selected && isPlusStyle -> MaterialTheme.colorScheme.primary
      selected -> MaterialTheme.colorScheme.surface
      else -> Color.Transparent
    }
  val fg =
    when {
      selected && isPlusStyle -> Color.White
      selected -> MaterialTheme.colorScheme.onSurface
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    shape = RoundedCornerShape(9.dp),
    color = bg,
    shadowElevation = if (selected) 1.dp else 0.dp,
    modifier =
      modifier.clip(RoundedCornerShape(9.dp)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (isPlusStyle) {
        Icon(
          imageVector = Icons.Filled.Verified,
          contentDescription = null,
          tint = if (selected) Color.White else PlusGold,
          modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = fg,
      )
    }
  }
}

@Composable
fun SimulatedAiNoticeBanner(
  modifier: Modifier = Modifier,
  isOnDeviceEngine: Boolean = true,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Filled.Shield,
        contentDescription = "Clinical AI Guardrail",
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text =
          if (isOnDeviceEngine) {
            "On-device triage rules active (server unavailable or not used for this result). Never generates medical diagnoses or prescriptions."
          } else {
            "Triage provided by the Cure Connect service. Never generates medical diagnoses or prescriptions."
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
      )
    }
  }
}

@Composable
fun FacilityBadge(facility: HospitalFacility, modifier: Modifier = Modifier) {
  val (bg, fg) =
    when (facility.tone) {
      AvailabilityTone.AVAILABLE -> EmeraldSoft to EmeraldDeep
      AvailabilityTone.BUSY -> AmberSoft to AmberDeep
      AvailabilityTone.UNAVAILABLE ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(8.dp),
    color = bg,
  ) {
    Text(
      text = "${facility.name}: ${facility.statusText}",
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun DoctorCard(
  doctor: Doctor,
  matchScoreLabel: String? = null,
  onToggleFollow: () -> Unit,
  primaryActionLabel: String? = null,
  onPrimaryAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val statusColors =
    when (doctor.dutyState) {
      DoctorDutyState.AVAILABLE_NOW -> EmeraldSoft to EmeraldDeep
      DoctorDutyState.ON_DUTY -> MaterialTheme.colorScheme.primaryContainer to ClinicalTealDark
      DoctorDutyState.IN_SURGERY,
      DoctorDutyState.AVAILABLE_SOON -> AmberSoft to AmberDeep
    }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val initials =
            doctor.name
              .removePrefix("Dr. ")
              .split(" ")
              .take(2)
              .mapNotNull { it.firstOrNull()?.uppercaseChar() }
              .joinToString("")
          Box(
            modifier =
              Modifier.size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = initials,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = doctor.name,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${doctor.specialty} · ${doctor.experienceYears} yrs exp",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = doctor.hospitalName,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        Icon(
          imageVector =
            if (doctor.isFollowed) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
          contentDescription = if (doctor.isFollowed) "Unfollow ${doctor.name}" else "Follow ${doctor.name}",
          tint =
            if (doctor.isFollowed) CrimsonEmergency
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier =
            Modifier.minimumInteractiveComponentSize()
              .clip(CircleShape)
              .clickable(onClick = onToggleFollow)
              .padding(8.dp)
              .testTag("follow_button_${doctor.id}"),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = statusColors.first,
        ) {
          Text(
            text = doctor.dutyLabel,
            style = MaterialTheme.typography.labelSmall,
            color = statusColors.second,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }

        if (matchScoreLabel != null) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = EmeraldSoft,
          ) {
            Text(
              text = matchScoreLabel,
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldDeep,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }

        if (doctor.visitCount > 0) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Text(
              text = "${doctor.visitCount} visits",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = doctor.credentials,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "Consult Fee: $${doctor.consultFeeUsd}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onToggleFollow,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(
              text = if (doctor.isFollowed) "Following" else "Follow",
              style = MaterialTheme.typography.labelMedium,
            )
          }

          if (primaryActionLabel != null && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              shape = RoundedCornerShape(10.dp),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(
                text = primaryActionLabel,
                style = MaterialTheme.typography.labelMedium,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun PlusUpgradePreviewCard(
  featureTitle: String,
  featureDescription: String,
  highlights: List<String>,
  onUpgradeToPlus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = CircleShape,
          color = PlusGoldSoft,
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Lock,
              contentDescription = "Plus Feature Locked",
              tint = PlusGold,
            )
          }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = PlusGoldSoft,
          ) {
            Text(
              text = "CURE CONNECT PLUS PREVIEW",
              style = MaterialTheme.typography.labelSmall,
              color = PlusGold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = featureTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      Text(
        text = featureDescription,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        highlights.forEach { bullet ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = EmeraldAvailable,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = bullet,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      Button(
        onClick = onUpgradeToPlus,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("unlock_plus_button"),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Verified,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Switch to Plus Member (Demo)")
      }
    }
  }
}

@Composable
fun EmergencySosDialog(
  onDismiss: () -> Unit,
  onTriggerCardiacPreset: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    icon = {
      Surface(
        shape = CircleShape,
        color = CrimsonSoft,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Filled.Warning,
            contentDescription = "Emergency SOS Alert",
            tint = CrimsonEmergency,
            modifier = Modifier.size(30.dp),
          )
        }
      }
    },
    title = {
      Text(
        text = "Emergency Quick-Access",
        style = MaterialTheme.typography.titleLarge,
        color = CrimsonEmergency,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text =
            "If you or someone nearby has chest pain, severe shortness of breath, stroke signs, heavy bleeding, or loss of consciousness, contact emergency services immediately.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = CrimsonSoft.copy(alpha = 0.65f),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.LocalHospital,
                contentDescription = null,
                tint = CrimsonEmergency,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Nearest 24/7 Emergency Hub",
                style = MaterialTheme.typography.labelLarge,
                color = CrimsonEmergency,
              )
            }
            Text(
              text = "St. Jude Heart & Vascular Institute · 1.8 km (6 mins)",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Cath Lab: Available · Cardiac ICU: 3 Beds Open",
              style = MaterialTheme.typography.labelSmall,
              color = EmeraldDeep,
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onTriggerCardiacPreset,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = CrimsonEmergency,
            contentColor = Color.White,
          ),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("sos_run_cardiac_triage"),
      ) {
        Icon(
          imageVector = Icons.Filled.NotificationsActive,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Emergency Triage & Route")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text("Close")
      }
    },
  )
}
