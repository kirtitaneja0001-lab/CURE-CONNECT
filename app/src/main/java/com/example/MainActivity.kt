package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Healing
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MainTab
import com.example.model.PlanTier
import com.example.ui.components.CarePulseTopHeader
import com.example.ui.components.EmergencySosDialog
import com.example.ui.screens.EmergencyCareScreen
import com.example.ui.screens.HospitalDetailScreen
import com.example.ui.screens.MyDoctorsScreen
import com.example.ui.screens.PostCallSummaryDialog
import com.example.ui.screens.RecoveryPlanScreen
import com.example.ui.screens.SimulatedVideoCallDialog
import com.example.ui.screens.TeleConsultScreen
import com.example.ui.theme.CarePulseTheme
import com.example.viewmodel.CarePulseViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      CarePulseTheme {
        CarePulseApp()
      }
    }
  }
}

@Composable
fun CarePulseApp(
  viewModel: CarePulseViewModel = viewModel(factory = CarePulseViewModel.Factory),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  // Push unsynced edits and pull fresh hospital/doctor availability every time the app comes forward.
  LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }

  LaunchedEffect(Unit) {
    viewModel.toastMessages.collect { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpandedWidth = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        CarePulseTopHeader(
          userProfile = uiState.userProfile,
          onPlanChange = viewModel::togglePlanTier,
          onSosClick = { viewModel.setShowSosSheet(true) },
        )
      },
      bottomBar = {
        if (!isExpandedWidth) {
          NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
            MainTab.entries.forEach { tab ->
              val selected = uiState.currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = {
                  Text(
                    text = tabShortLabel(tab),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        if (isExpandedWidth) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            MainTab.entries.forEach { tab ->
              val selected = uiState.currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tabShortLabel(tab)) },
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}"),
              )
            }
          }
        }

        val activeContentModifier = Modifier.weight(1f).fillMaxHeight()
        when (uiState.currentTab) {
          MainTab.EMERGENCY -> {
            val selectedHospital = uiState.selectedHospital
            if (selectedHospital != null) {
              HospitalDetailScreen(
                hospital = selectedHospital,
                uiState = uiState,
                onBack = { viewModel.selectHospital(null) },
                onToggleFollowDoctor = viewModel::toggleFollowDoctor,
                onStartTeleConsult = viewModel::startStandardCall,
                onSelectPreArrivalDoctor = viewModel::selectPreArrivalDoctor,
                onConsentChange = viewModel::setPreArrivalConsent,
                onSendPreArrivalAlert = viewModel::sendPreArrivalAlert,
                modifier = activeContentModifier,
              )
            } else {
              EmergencyCareScreen(
                uiState = uiState,
                onSymptomInputChange = viewModel::updateSymptomInput,
                onSubmitQuery = viewModel::submitSymptomQuery,
                onClearAssessment = viewModel::clearAssessment,
                onToggleCompareMode = viewModel::toggleCompareMode,
                onSelectHospital = { hospitalId -> viewModel.selectHospital(hospitalId) },
                onQuickNavigateTab = viewModel::selectTab,
                modifier = activeContentModifier,
              )
            }
          }

          MainTab.MY_DOCTORS -> {
            MyDoctorsScreen(
              uiState = uiState,
              onUpgradeToPlus = { viewModel.togglePlanTier(PlanTier.PLUS) },
              onTogglePersonalizationConsent = viewModel::togglePersonalizationConsent,
              onToggleFollowDoctor = viewModel::toggleFollowDoctor,
              onSelectSpecialtyFilter = viewModel::setDiscoverSpecialtyFilter,
              onSelectHospitalFilter = viewModel::setDiscoverHospitalFilter,
              onStartTeleConsult = viewModel::startStandardCall,
              modifier = activeContentModifier,
            )
          }

          MainTab.RECOVERY -> {
            RecoveryPlanScreen(
              uiState = uiState,
              onUpgradeToPlus = { viewModel.togglePlanTier(PlanTier.PLUS) },
              onToggleMedicationTaken = viewModel::toggleMedicationTaken,
              onToggleActivityCompleted = viewModel::toggleActivityCompleted,
              onTriggerReminder = viewModel::triggerMedicationReminderToast,
              modifier = activeContentModifier,
            )
          }

          MainTab.TELE_CONSULT -> {
            TeleConsultScreen(
              uiState = uiState,
              onUpgradeToPlus = { viewModel.togglePlanTier(PlanTier.PLUS) },
              onToggleFollowDoctor = viewModel::toggleFollowDoctor,
              onStartStandardCall = viewModel::startStandardCall,
              onStartPriorityConnect = viewModel::startPriorityConnect,
              onToggleCallMute = viewModel::toggleCallMute,
              onToggleCallVideo = viewModel::toggleCallVideo,
              onToggleCallSpeaker = viewModel::toggleCallSpeaker,
              onEndCall = viewModel::endCallAndGenerateSummary,
              onDismissSummary = viewModel::dismissPostCallSummary,
              modifier = activeContentModifier,
            )
          }
        }
      }
    }
  }

  if (uiState.showSosSheet) {
    EmergencySosDialog(
      onDismiss = { viewModel.setShowSosSheet(false) },
      onTriggerCardiacPreset = viewModel::triggerImmediateCardiacEmergencyPreset,
    )
  }

  val activeCall = uiState.activeCallSession
  if (activeCall != null) {
    SimulatedVideoCallDialog(
      session = activeCall,
      onToggleMute = viewModel::toggleCallMute,
      onToggleVideo = viewModel::toggleCallVideo,
      onToggleSpeaker = viewModel::toggleCallSpeaker,
      onEndCall = viewModel::endCallAndGenerateSummary,
    )
  }

  val summary = uiState.postCallSummary
  if (summary != null) {
    PostCallSummaryDialog(
      summary = summary,
      onDismiss = viewModel::dismissPostCallSummary,
    )
  }
}

private fun tabShortLabel(tab: MainTab): String =
  when (tab) {
    MainTab.EMERGENCY -> "Emergency"
    MainTab.MY_DOCTORS -> "My Doctors"
    MainTab.RECOVERY -> "Recovery"
    MainTab.TELE_CONSULT -> "Tele-Consult"
  }

private fun tabIcon(tab: MainTab, selected: Boolean) =
  when (tab) {
    MainTab.EMERGENCY ->
      if (selected) Icons.Filled.LocalHospital else Icons.Outlined.LocalHospital
    MainTab.MY_DOCTORS ->
      if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    MainTab.RECOVERY ->
      if (selected) Icons.Filled.Healing else Icons.Outlined.Healing
    MainTab.TELE_CONSULT ->
      if (selected) Icons.Filled.Call else Icons.Outlined.Call
  }
