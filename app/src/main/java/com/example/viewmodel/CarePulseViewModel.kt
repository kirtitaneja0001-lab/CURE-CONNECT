package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.CureConnectApp
import com.example.data.CareRepository
import com.example.data.DemoSeedData
import com.example.model.ActiveCallSession
import com.example.model.Doctor
import com.example.model.DoctorDutyState
import com.example.model.Hospital
import com.example.model.MainTab
import com.example.model.PlanTier
import com.example.model.PostCallSummary
import com.example.model.PreArrivalStage
import com.example.model.RecoveryPlan
import com.example.model.TriageAssessment
import com.example.model.TriageMessage
import com.example.model.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CarePulseUiState(
  val userProfile: UserProfile = DemoSeedData.initialUserProfile,
  val currentTab: MainTab = MainTab.EMERGENCY,
  val hospitals: List<Hospital> = DemoSeedData.hospitals,
  val doctors: List<Doctor> = DemoSeedData.doctors,
  val recoveryPlan: RecoveryPlan = DemoSeedData.initialRecoveryPlan,
  // Data layer status
  val isSyncing: Boolean = false,
  val isOffline: Boolean = false,
  val consultationHistory: List<PostCallSummary> = emptyList(),
  // Emergency & Triage state
  val symptomInput: String = "",
  val triageMessages: List<TriageMessage> = listOf(CarePulseViewModel.WELCOME_MESSAGE),
  val isAssessing: Boolean = false,
  val currentAssessment: TriageAssessment? = null,
  val compareMode: Boolean = false,
  val selectedHospitalId: String? = null,
  val selectedPreArrivalDoctorId: String? = null,
  val preArrivalConsentChecked: Boolean = false,
  val preArrivalStage: PreArrivalStage = PreArrivalStage.IDLE,
  val showSosSheet: Boolean = false,
  // My Doctors filters
  val discoverSpecialtyFilter: String = "All",
  val discoverHospitalFilter: String = "All",
  // Tele-Consult state
  val activeCallSession: ActiveCallSession? = null,
  val postCallSummary: PostCallSummary? = null,
) {
  val isPlus: Boolean
    get() = userProfile.planTier == PlanTier.PLUS

  val selectedHospital: Hospital?
    get() = hospitals.find { it.id == selectedHospitalId }

  val rankedHospitals: List<Hospital>
    get() {
      val ids = currentAssessment?.rankedHospitalIds ?: return hospitals
      val byId = hospitals.associateBy { it.id }
      val ordered = ids.mapNotNull { byId[it] }
      val remaining = hospitals.filter { it.id !in ids }
      return ordered + remaining
    }
}

/**
 * UI state is derived from Room (via [CareRepository]); the ViewModel only holds transient UI
 * state (selected tab, filters, in-progress call, ...). Network sync happens in the repository.
 */
class CarePulseViewModel(private val repository: CareRepository) : ViewModel() {

  private val _uiState = MutableStateFlow(CarePulseUiState())
  val uiState: StateFlow<CarePulseUiState> = _uiState.asStateFlow()

  private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

  private var preArrivalJob: Job? = null
  private var callTimerJob: Job? = null

  /** Completes once the database has been seeded, so [refresh] never races first-run seeding. */
  private val seedJob: Job = viewModelScope.launch { repository.seedIfEmpty() }

  init {
    // Empty emissions (tables not seeded yet) are ignored so the first frame never flashes blank.
    viewModelScope.launch {
      repository.hospitals.collect { list ->
        if (list.isNotEmpty()) _uiState.update { it.copy(hospitals = list) }
      }
    }
    viewModelScope.launch {
      repository.doctors.collect { list ->
        if (list.isNotEmpty()) _uiState.update { it.copy(doctors = list) }
      }
    }
    viewModelScope.launch {
      repository.recoveryPlan.collect { plan ->
        if (plan != null) _uiState.update { it.copy(recoveryPlan = plan) }
      }
    }
    viewModelScope.launch {
      repository.userProfile.collect { profile ->
        if (profile != null) _uiState.update { it.copy(userProfile = profile) }
      }
    }
    viewModelScope.launch {
      repository.triageMessages.collect { saved ->
        _uiState.update { it.copy(triageMessages = listOf(WELCOME_MESSAGE) + saved) }
      }
    }
    viewModelScope.launch {
      repository.consultations.collect { history ->
        _uiState.update { it.copy(consultationHistory = history) }
      }
    }
  }

  /** Pushes unsynced edits and pulls fresh data. Safe to call often; overlapping calls are ignored. */
  fun refresh() {
    if (_uiState.value.isSyncing) return
    _uiState.update { it.copy(isSyncing = true) }
    viewModelScope.launch {
      seedJob.join()
      val result = repository.refresh()
      val wasOffline = _uiState.value.isOffline
      _uiState.update { it.copy(isSyncing = false, isOffline = result.isFailure) }
      if (result.isFailure && !wasOffline) {
        _toastMessages.tryEmit("Offline — showing saved data")
      }
    }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(currentTab = tab) }
  }

  fun togglePlanTier(tier: PlanTier) {
    viewModelScope.launch { repository.setPlanTier(tier) }
    val notice =
      if (tier == PlanTier.PLUS) "Switched to Plus Member — all Plus features unlocked"
      else "Switched to Free / Core tier — Plus previews active"
    _toastMessages.tryEmit(notice)
  }

  fun togglePersonalizationConsent(granted: Boolean) {
    viewModelScope.launch { repository.setPersonalizationConsent(granted) }
  }

  fun setShowSosSheet(show: Boolean) {
    _uiState.update { it.copy(showSosSheet = show) }
  }

  fun triggerImmediateCardiacEmergencyPreset() {
    _uiState.update {
      it.copy(
        showSosSheet = false,
        currentTab = MainTab.EMERGENCY,
        selectedHospitalId = null,
      )
    }
    submitSymptomQuery("Suspected heart pain / chest tightness")
  }

  fun updateSymptomInput(input: String) {
    _uiState.update { it.copy(symptomInput = input) }
  }

  fun submitSymptomQuery(rawQuery: String = _uiState.value.symptomInput) {
    val query = rawQuery.trim()
    if (query.isEmpty() || _uiState.value.isAssessing) return

    val userMessage =
      TriageMessage(
        id = "user_${System.currentTimeMillis()}",
        isUser = true,
        text = query,
        timestampLabel = "${_uiState.value.userProfile.name} · Just now",
      )

    _uiState.update {
      it.copy(
        symptomInput = "",
        isAssessing = true,
        selectedHospitalId = null,
        preArrivalStage = PreArrivalStage.IDLE,
        preArrivalConsentChecked = false,
      )
    }

    viewModelScope.launch {
      // The chat list updates from Room, so persisting the message is what shows it.
      repository.addTriageMessage(userMessage)

      val assessment = repository.assessSymptoms(query, _uiState.value.hospitals)
      val replyText =
        if (assessment.isRedFlag) {
          "${assessment.redFlagHeadline}\n${assessment.clinicalSummary}"
        } else {
          "Specialty needed: ${assessment.detectedSpecialty} (${assessment.requiredEquipment.joinToString(", ")}). ${assessment.clinicalSummary}"
        }
      repository.addTriageMessage(
        TriageMessage(
          id = "ai_${System.currentTimeMillis()}",
          isUser = false,
          text = replyText,
          timestampLabel =
            if (assessment.isSimulatedFallback) "On-device Triage Engine" else "Cure Connect Triage",
        )
      )
      _uiState.update { it.copy(isAssessing = false, currentAssessment = assessment) }
    }
  }

  fun clearAssessment() {
    preArrivalJob?.cancel()
    _uiState.update {
      it.copy(
        currentAssessment = null,
        selectedHospitalId = null,
        compareMode = false,
        preArrivalStage = PreArrivalStage.IDLE,
        preArrivalConsentChecked = false,
      )
    }
  }

  fun toggleCompareMode() {
    _uiState.update { it.copy(compareMode = !it.compareMode) }
  }

  fun selectHospital(hospitalId: String?) {
    preArrivalJob?.cancel()
    val defaultDocId =
      hospitalId?.let { id ->
        _uiState.value.doctors.firstOrNull { it.hospitalId == id }?.id
      }
    _uiState.update {
      it.copy(
        selectedHospitalId = hospitalId,
        selectedPreArrivalDoctorId = defaultDocId,
        preArrivalConsentChecked = false,
        preArrivalStage = PreArrivalStage.IDLE,
      )
    }
  }

  fun selectPreArrivalDoctor(doctorId: String) {
    _uiState.update { it.copy(selectedPreArrivalDoctorId = doctorId) }
  }

  fun setPreArrivalConsent(checked: Boolean) {
    _uiState.update { it.copy(preArrivalConsentChecked = checked) }
  }

  fun sendPreArrivalAlert() {
    val state = _uiState.value
    val hospital = state.selectedHospital ?: return
    if (!state.preArrivalConsentChecked) return

    preArrivalJob?.cancel()
    _uiState.update { it.copy(preArrivalStage = PreArrivalStage.SENT) }

    preArrivalJob =
      viewModelScope.launch {
        val created = repository.createPreArrivalAlert(hospital.id, state.selectedPreArrivalDoctorId)
        if (created == null) {
          simulatePreArrivalOffline(hospital.shortName)
          return@launch
        }

        var alert = requireNotNull(created)
        var polls = 0
        while (alert.stage != PreArrivalStage.BAY_ASSIGNED && polls < MAX_ALERT_POLLS) {
          delay(ALERT_POLL_MS)
          polls++
          repository.getPreArrivalAlert(alert.id)?.let { latest ->
            alert = latest
            _uiState.update { it.copy(preArrivalStage = latest.stage) }
          }
        }

        _toastMessages.tryEmit(
          if (alert.stage == PreArrivalStage.BAY_ASSIGNED) {
            "${alert.bay ?: "ER bay"} assigned at ${hospital.shortName}"
          } else {
            // Don't claim the hospital is ready when we never got confirmation.
            "No confirmation from ${hospital.shortName} yet — call them or 911 / 112 if urgent"
          }
        )
      }
  }

  /** Demo-only path when the API can't be reached. Says so plainly: nobody was notified. */
  private suspend fun simulatePreArrivalOffline(hospitalShortName: String) {
    _toastMessages.tryEmit("Offline: alert is simulated, ${hospitalShortName} was NOT notified")
    delay(1400)
    _uiState.update { it.copy(preArrivalStage = PreArrivalStage.ACKNOWLEDGED) }
    delay(1800)
    _uiState.update { it.copy(preArrivalStage = PreArrivalStage.BAY_ASSIGNED) }
  }

  fun toggleFollowDoctor(doctorId: String) {
    val doctor = _uiState.value.doctors.firstOrNull { it.id == doctorId } ?: return
    val nowFollowing = !doctor.isFollowed
    viewModelScope.launch { repository.setDoctorFollowed(doctorId, nowFollowing) }
    _toastMessages.tryEmit(
      if (nowFollowing) "Following ${doctor.name}" else "Unfollowed ${doctor.name}"
    )
  }

  fun setDiscoverSpecialtyFilter(specialty: String) {
    _uiState.update { it.copy(discoverSpecialtyFilter = specialty) }
  }

  fun setDiscoverHospitalFilter(hospitalName: String) {
    _uiState.update { it.copy(discoverHospitalFilter = hospitalName) }
  }

  fun toggleMedicationTaken(medId: String) {
    val med = _uiState.value.recoveryPlan.medications.firstOrNull { it.id == medId } ?: return
    viewModelScope.launch { repository.setMedicationTaken(medId, !med.isTaken) }
  }

  fun toggleActivityCompleted(activityId: String) {
    val item =
      _uiState.value.recoveryPlan.activityChecklist.firstOrNull { it.id == activityId } ?: return
    viewModelScope.launch { repository.setActivityCompleted(activityId, !item.isCompleted) }
  }

  fun triggerMedicationReminderToast() {
    val nextDue = _uiState.value.recoveryPlan.medications.firstOrNull { !it.isTaken }
    val message =
      if (nextDue != null) {
        "Med Reminder: ${nextDue.name} (${nextDue.dosage}) scheduled at ${nextDue.scheduledTime} — ${nextDue.mealRule}"
      } else {
        "All scheduled medications for today are marked as taken!"
      }
    _toastMessages.tryEmit(message)
  }

  fun startStandardCall(doctor: Doctor) {
    startCallInternal(doctor = doctor, isPriority = false)
  }

  fun startPriorityConnect() {
    if (!_uiState.value.isPlus) {
      _toastMessages.tryEmit("Priority Connect requires Plus Membership")
      return
    }
    val onCallDoctor =
      _uiState.value.doctors.firstOrNull {
        it.dutyState == DoctorDutyState.AVAILABLE_NOW
      } ?: _uiState.value.doctors.first()
    startCallInternal(doctor = onCallDoctor, isPriority = true)
  }

  private fun startCallInternal(doctor: Doctor, isPriority: Boolean) {
    callTimerJob?.cancel()
    _uiState.update {
      it.copy(
        postCallSummary = null,
        activeCallSession =
          ActiveCallSession(
            doctor = doctor,
            isPriorityConnect = isPriority,
            isConnectingQueue = isPriority,
            queueSecondsRemaining = if (isPriority) 5 else 0,
            callDurationSeconds = 0,
            isMuted = false,
            isVideoEnabled = true,
            isSpeakerOn = true,
          ),
      )
    }

    callTimerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000)
          _uiState.update { state ->
            val session = state.activeCallSession ?: return@update state
            val updated =
              if (session.isConnectingQueue) {
                if (session.queueSecondsRemaining > 1) {
                  session.copy(queueSecondsRemaining = session.queueSecondsRemaining - 1)
                } else {
                  session.copy(isConnectingQueue = false, queueSecondsRemaining = 0)
                }
              } else {
                session.copy(callDurationSeconds = session.callDurationSeconds + 1)
              }
            state.copy(activeCallSession = updated)
          }
        }
      }
  }

  fun toggleCallMute() {
    _uiState.update { state ->
      val session = state.activeCallSession ?: return@update state
      state.copy(activeCallSession = session.copy(isMuted = !session.isMuted))
    }
  }

  fun toggleCallVideo() {
    _uiState.update { state ->
      val session = state.activeCallSession ?: return@update state
      state.copy(activeCallSession = session.copy(isVideoEnabled = !session.isVideoEnabled))
    }
  }

  fun toggleCallSpeaker() {
    _uiState.update { state ->
      val session = state.activeCallSession ?: return@update state
      state.copy(activeCallSession = session.copy(isSpeakerOn = !session.isSpeakerOn))
    }
  }

  fun endCallAndGenerateSummary() {
    callTimerJob?.cancel()
    val session = _uiState.value.activeCallSession ?: return
    val mins = session.callDurationSeconds / 60
    val secs = session.callDurationSeconds % 60
    val durationFormatted = String.format("%02d:%02d", mins, secs)

    val summary =
      PostCallSummary(
        doctorName = session.doctor.name,
        specialty = session.doctor.specialty,
        hospitalName = session.doctor.hospitalName,
        durationFormatted =
          if (session.isConnectingQueue) "00:12 (Cancelled in Queue)" else durationFormatted,
        feeUsd = if (session.isPriorityConnect) 0 else session.doctor.consultFeeUsd,
        clinicalNotes =
          "Reviewed patient-reported status and current active medications. Clinician advised continuing prescribed regimen and monitoring resting vitals twice daily.",
        ePrescriptionItems =
          listOf(
            "Continue Clopidogrel 75mg (1 tab daily with breakfast)",
            "Continue Metoprolol 25mg (1 tab 8:00 AM & 8:00 PM)",
            "Oral hydration & resting BP log for 7 days",
          ),
        followUpAdvice =
          "Seek immediate in-person ER evaluation if chest tightness, dizziness, or shortness of breath develops. Routine follow-up in 7 days.",
        isPriorityConnect = session.isPriorityConnect,
      )

    _uiState.update {
      it.copy(
        activeCallSession = null,
        postCallSummary = summary,
      )
    }

    // Calls cancelled while still in the priority queue never connected, so there is nothing to save.
    if (!session.isConnectingQueue) {
      viewModelScope.launch {
        repository.saveConsultation(session.doctor.id, session.callDurationSeconds, summary)
      }
    }
  }

  fun dismissPostCallSummary() {
    _uiState.update { it.copy(postCallSummary = null) }
  }

  override fun onCleared() {
    super.onCleared()
    preArrivalJob?.cancel()
    callTimerJob?.cancel()
  }

  companion object {
    private const val ALERT_POLL_MS = 1500L
    private const val MAX_ALERT_POLLS = 8

    val WELCOME_MESSAGE =
      TriageMessage(
        id = "welcome",
        isUser = false,
        text = "What medical issue are you experiencing, or what type of care are you searching for?",
        timestampLabel = "Cure Connect Triage",
      )

    val Factory: ViewModelProvider.Factory = viewModelFactory {
      initializer {
        val app = this[APPLICATION_KEY] as CureConnectApp
        CarePulseViewModel(app.container.repository)
      }
    }
  }
}
