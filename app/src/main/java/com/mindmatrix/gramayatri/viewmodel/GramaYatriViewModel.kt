package com.mindmatrix.gramayatri.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.gramayatri.BuildConfig
import com.mindmatrix.gramayatri.ai.EtaAdvisor
import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.CrowdingLevel
import com.mindmatrix.gramayatri.data.model.PingType
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.model.UserRequirement
import com.mindmatrix.gramayatri.data.repository.TransitRepository
import com.mindmatrix.gramayatri.data.source.RealRuralRouteData
import com.mindmatrix.gramayatri.domain.EtaCalculator
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GramaYatriViewModel(
    private val repository: TransitRepository,
    private val etaAdvisor: EtaAdvisor
) : ViewModel() {
    private val selection = MutableStateFlow(
        UserSelection(
            stopId = RealRuralRouteData.sh102Route.defaultStopId,
            requirement = UserRequirement.STUDENT
        )
    )
    private val clock = MutableStateFlow(System.currentTimeMillis())
    private val _uiState = MutableStateFlow(GramaYatriUiState(syncMode = syncModeLabel()))
    val uiState: StateFlow<GramaYatriUiState> = _uiState.asStateFlow()

    private var aiJob: Job? = null
    private var lastAiSignature = ""

    init {
        viewModelScope.launch {
            while (true) {
                clock.value = System.currentTimeMillis()
                delay(30_000L)
            }
        }

        viewModelScope.launch {
            combine(
                repository.route,
                repository.pings,
                repository.alerts,
                clock,
                selection
            ) { route, pings, alerts, nowMillis, userSelection ->
                val latestPing = pings.maxByOrNull { it.timestampMillis }
                val predictions = EtaCalculator.calculate(route, latestPing, nowMillis)
                val selectedStop = route.stopById(userSelection.stopId) ?: route.stops.first()
                GramaYatriUiState(
                    route = route,
                    selectedStopId = selectedStop.id,
                    selectedRequirement = userSelection.requirement,
                    selectedStop = selectedStop,
                    selectedPrediction = predictions.firstOrNull { it.stop.id == selectedStop.id },
                    predictions = predictions,
                    pings = pings,
                    alerts = alerts,
                    aiBrief = _uiState.value.aiBrief,
                    nowMillis = nowMillis,
                    isAiRefreshing = _uiState.value.isAiRefreshing,
                    syncMode = syncModeLabel()
                )
            }.collect { snapshot ->
                _uiState.value = snapshot
                val signature = snapshot.aiSignature()
                if (signature != lastAiSignature) {
                    lastAiSignature = signature
                    refreshAiBrief(snapshot)
                }
            }
        }
    }

    fun selectRequirement(requirement: UserRequirement) {
        selection.update { it.copy(requirement = requirement) }
    }

    fun selectStop(stopId: String) {
        selection.update { it.copy(stopId = stopId) }
    }

    fun submitPing(
        stopId: String,
        pingType: PingType,
        crowding: CrowdingLevel,
        reporterName: String,
        note: String
    ) {
        viewModelScope.launch {
            val cleanName = reporterName.trim().ifBlank { "Passenger" }
            val reliability = when {
                cleanName.equals("Ravi", ignoreCase = true) -> 91
                cleanName.length >= 3 -> 86
                else -> 78
            }
            val ping = BusPing(
                id = UUID.randomUUID().toString(),
                routeId = uiState.value.route.id,
                stopId = stopId,
                reporterName = cleanName,
                type = pingType,
                crowding = crowding,
                note = note.trim(),
                timestampMillis = System.currentTimeMillis(),
                reliabilityScore = reliability
            )
            repository.submitPing(ping)
            selectStop(stopId)
        }
    }

    fun submitAlert(
        stopId: String,
        severity: AlertSeverity,
        rawMessage: String,
        reporterName: String
    ) {
        viewModelScope.launch {
            val route = uiState.value.route
            val stop = route.stopById(stopId) ?: route.stops.first()
            _uiState.update { it.copy(isAiRefreshing = true) }
            val body = etaAdvisor.rewriteAlert(rawMessage, stop, severity)
            val source = reporterName.trim().ifBlank { "Passenger" }
            val alert = TransitAlert(
                id = UUID.randomUUID().toString(),
                routeId = route.id,
                stopId = stop.id,
                title = severityTitle(severity, stop.name),
                body = body,
                severity = severity,
                source = "Reported by $source",
                reportedAtMillis = System.currentTimeMillis(),
                verifiedVotes = 0
            )
            repository.submitAlert(alert)
            _uiState.update { it.copy(isAiRefreshing = false) }
        }
    }

    private fun refreshAiBrief(snapshot: GramaYatriUiState) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiRefreshing = true) }
            val brief = etaAdvisor.buildBrief(
                route = snapshot.route,
                requirement = snapshot.selectedRequirement,
                selectedStop = snapshot.selectedStop,
                pings = snapshot.pings,
                predictions = snapshot.predictions,
                alerts = snapshot.alerts
            )
            _uiState.update {
                it.copy(
                    aiBrief = brief,
                    isAiRefreshing = false
                )
            }
        }
    }

    private fun GramaYatriUiState.aiSignature(): String {
        val latestPingId = pings.maxByOrNull { it.timestampMillis }?.id.orEmpty()
        val latestAlertId = alerts.maxByOrNull { it.reportedAtMillis }?.id.orEmpty()
        return listOf(
            selectedStopId,
            selectedRequirement.name,
            latestPingId,
            latestAlertId
        ).joinToString("|")
    }

    private fun syncModeLabel(): String =
        if (BuildConfig.FIREBASE_DATABASE_URL.isBlank()) "Offline demo" else "Firebase live"

    private fun severityTitle(severity: AlertSeverity, stopName: String): String = when (severity) {
        AlertSeverity.INFO -> "Update at $stopName"
        AlertSeverity.DELAY -> "Delay near $stopName"
        AlertSeverity.CANCELLED -> "Cancellation report"
        AlertSeverity.ROAD_BLOCK -> "Road issue near $stopName"
    }
}
