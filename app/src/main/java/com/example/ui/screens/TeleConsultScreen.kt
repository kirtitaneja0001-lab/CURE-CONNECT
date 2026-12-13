package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ActiveCallSession
import com.example.model.Doctor
import com.example.model.PostCallSummary
import com.example.ui.components.DoctorCard
import com.example.ui.theme.ClinicalTeal
import com.example.ui.theme.ClinicalTealDark
import com.example.ui.theme.CrimsonEmergency
import com.example.ui.theme.EmeraldAvailable
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.PlusGold
import com.example.ui.theme.PlusGoldSoft
import com.example.viewmodel.CarePulseUiState

@Composable
fun TeleConsultScreen(
  uiState: CarePulseUiState,
  onUpgradeToPlus: () -> Unit,
  onToggleFollowDoctor: (String) -> Unit,
  onStartStandardCall: (Doctor) -> Unit,
  onStartPriorityConnect: () -> Unit,
  onToggleCallMute: () -> Unit,
  onToggleCallVideo: () -> Unit,
  onToggleCallSpeaker: () -> Unit,
  onEndCall: () -> Unit,
  onDismissSummary: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 4.2 Instant Priority Doctor Calling (Plus Only)
      item {
        PriorityConnectCard(
          isPlus = uiState.isPlus,
          onStartPriorityConnect = onStartPriorityConnect,
          onUpgradeToPlus = onUpgradeToPlus,
        )
      }

      // 4.1 Standard Doctor Calling (Free & Plus)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Available Doctors for Video / Audio Consult",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "Transparent consultation fees shown upfront before connecting.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      items(uiState.doctors, key = { "tele_${it.id}" }) { doctor ->
        DoctorCard(
          doctor = doctor,
          onToggleFollow = { onToggleFollowDoctor(doctor.id) },
          primaryActionLabel = "Call · $${doctor.consultFeeUsd}",
          onPrimaryAction = { onStartStandardCall(doctor) },
        )
      }
    }
  }

  val activeCall = uiState.activeCallSession
  if (activeCall != null) {
    SimulatedVideoCallDialog(
      session = activeCall,
      onToggleMute = onToggleCallMute,
      onToggleVideo = onToggleCallVideo,
      onToggleSpeaker = onToggleCallSpeaker,
      onEndCall = onEndCall,
    )
  }

  val summary = uiState.postCallSummary
  if (summary != null) {
    PostCallSummaryDialog(
      summary = summary,
      onDismiss = onDismissSummary,
    )
  }
}

@Composable
private fun PriorityConnectCard(
  isPlus: Boolean,
  onStartPriorityConnect: () -> Unit,
  onUpgradeToPlus: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.linearGradient(
              listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                MaterialTheme.colorScheme.surface,
              )
            )
          )
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ClinicalTeal,
            modifier = Modifier.size(38.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = null,
                tint = Color.White,
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Instant Priority Doctor Calling",
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Included with Cure Connect Plus",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = PlusGoldSoft,
        ) {
          Text(
            text = "PLUS ONLY",
            style = MaterialTheme.typography.labelSmall,
            color = PlusGold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text =
              "Target connection time of 2–5 minutes based on live doctor availability (not a guaranteed SLA). Demo connects in ~5 seconds.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (isPlus) {
        Button(
          onClick = onStartPriorityConnect,
          shape = RoundedCornerShape(12.dp),
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("priority_connect_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Bolt,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Priority Connect (Target: 2–5 mins)")
        }
      } else {
        Button(
          onClick = onUpgradeToPlus,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = PlusGold,
              contentColor = Color.White,
            ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Unlock Priority Connect with Plus")
        }
      }
    }
  }
}

@Composable
fun SimulatedVideoCallDialog(
  session: ActiveCallSession,
  onToggleMute: () -> Unit,
  onToggleVideo: () -> Unit,
  onToggleSpeaker: () -> Unit,
  onEndCall: () -> Unit,
) {
  val mins = session.callDurationSeconds / 60
  val secs = session.callDurationSeconds % 60
  val timerLabel = String.format("%02d:%02d", mins, secs)

  Dialog(
    onDismissRequest = {},
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = ClinicalTealDark,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Top status pill
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White.copy(alpha = 0.14f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector =
                  if (session.isPriorityConnect) Icons.Filled.Bolt else Icons.Filled.Verified,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (session.isPriorityConnect) "Priority Connect Tele-Consult"
                  else "Standard Tele-Consult · $${session.doctor.consultFeeUsd}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
              )
            }
          }
        }

        // Center Doctor Video / Queue Avatar
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          val initials =
            session.doctor.name
              .removePrefix("Dr. ")
              .split(" ")
              .take(2)
              .mapNotNull { it.firstOrNull()?.uppercaseChar() }
              .joinToString("")
          Box(
            modifier =
              Modifier.size(112.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
          ) {
            if (session.isConnectingQueue) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(112.dp),
              )
            }
            Text(
              text = initials,
              style = MaterialTheme.typography.headlineMedium,
              color = Color.White,
            )
          }

          Text(
            text = session.doctor.name,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "${session.doctor.specialty} · ${session.doctor.hospitalName}",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
          )

          if (session.isConnectingQueue) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color.White.copy(alpha = 0.16f),
            ) {
              Text(
                text = "Priority Queue: Connecting in ${session.queueSecondsRemaining}s...",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              )
            }
          } else {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = EmeraldAvailable,
            ) {
              Text(
                text = "Connected · $timerLabel",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
              )
            }
            Text(
              text =
                if (session.isVideoEnabled) "HD Encrypted Video Active (Simulated)"
                else "Audio-Only Mode",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.78f),
            )
          }
        }

        // Bottom call controls
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CallControlCircle(
              icon = if (session.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
              label = if (session.isMuted) "Muted" else "Mic",
              active = !session.isMuted,
              onClick = onToggleMute,
            )
            CallControlCircle(
              icon = if (session.isVideoEnabled) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
              label = if (session.isVideoEnabled) "Video" else "Cam Off",
              active = session.isVideoEnabled,
              onClick = onToggleVideo,
            )
            CallControlCircle(
              icon = Icons.Filled.VolumeUp,
              label = "Speaker",
              active = session.isSpeakerOn,
              onClick = onToggleSpeaker,
            )
          }

          Button(
            onClick = onEndCall,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = CrimsonEmergency,
                contentColor = Color.White,
              ),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier =
              Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("end_call_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.CallEnd,
              contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("End Call & View Post-Call Summary")
          }
        }
      }
    }
  }
}

@Composable
private fun CallControlCircle(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Surface(
      shape = CircleShape,
      color =
        if (active) Color.White.copy(alpha = 0.22f)
        else Color.Black.copy(alpha = 0.35f),
    ) {
      IconButton(
        onClick = onClick,
        modifier = Modifier.size(56.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
        )
      }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color.White.copy(alpha = 0.9f),
    )
  }
}

@Composable
fun PostCallSummaryDialog(
  summary: PostCallSummary,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
    icon = {
      Icon(
        imageVector = Icons.Filled.Description,
        contentDescription = "Post-Call Summary",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(32.dp),
      )
    },
    title = {
      Text(
        text = "Post-Call Summary & E-Prescription",
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = EmeraldSoft.copy(alpha = 0.6f),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Text(
              text = "${summary.doctorName} · ${summary.specialty}",
              style = MaterialTheme.typography.titleSmall,
              color = EmeraldDeep,
            )
            Text(
              text =
                "Duration: ${summary.durationFormatted} · Fee: ${if (summary.isPriorityConnect) "$0 (Plus Priority)" else "$${summary.feeUsd}"}",
              style = MaterialTheme.typography.bodySmall,
              color = EmeraldDeep,
            )
          }
        }

        Text(
          text = "Clinician Consultation Notes",
          style = MaterialTheme.typography.labelLarge,
        )
        Text(
          text = summary.clinicalNotes,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider()

        Text(
          text = "E-Prescription (Clinician-Approved)",
          style = MaterialTheme.typography.labelLarge,
        )
        summary.ePrescriptionItems.forEach { rx ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.CheckCircle,
              contentDescription = null,
              tint = EmeraldAvailable,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = rx,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = "Follow-Up Advice: ${summary.followUpAdvice}",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(10.dp),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("close_post_call_summary"),
      ) {
        Text("Done")
      }
    },
  )
}
