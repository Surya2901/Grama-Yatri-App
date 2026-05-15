package com.mindmatrix.gramayatri.data.repository

import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.CrowdingLevel
import com.mindmatrix.gramayatri.data.model.PingType
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.source.RealRuralRouteData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryTransitRepository(
    seedTimeMillis: Long = System.currentTimeMillis()
) : TransitRepository {
    private val routeProfile = RealRuralRouteData.sh102Route
    private val _route = MutableStateFlow(routeProfile)
    private val _pings = MutableStateFlow(seedPings(seedTimeMillis))
    private val _alerts = MutableStateFlow(seedAlerts(seedTimeMillis))

    override val route: StateFlow<RouteProfile> = _route.asStateFlow()
    override val pings: StateFlow<List<BusPing>> = _pings.asStateFlow()
    override val alerts: StateFlow<List<TransitAlert>> = _alerts.asStateFlow()

    override suspend fun submitPing(ping: BusPing) {
        _pings.update { existing ->
            (listOf(ping) + existing)
                .distinctBy { it.id }
                .sortedByDescending { it.timestampMillis }
                .take(40)
        }
    }

    override suspend fun submitAlert(alert: TransitAlert) {
        _alerts.update { existing ->
            (listOf(alert) + existing)
                .distinctBy { it.id }
                .sortedByDescending { it.reportedAtMillis }
                .take(40)
        }
    }

    fun replacePings(remotePings: List<BusPing>) {
        if (remotePings.isNotEmpty()) {
            _pings.value = remotePings.sortedByDescending { it.timestampMillis }.take(40)
        }
    }

    fun replaceAlerts(remoteAlerts: List<TransitAlert>) {
        if (remoteAlerts.isNotEmpty()) {
            _alerts.value = remoteAlerts.sortedByDescending { it.reportedAtMillis }.take(40)
        }
    }

    private fun seedPings(now: Long): List<BusPing> = listOf(
        BusPing(
            id = "seed-ravi-jayachamarajapura",
            routeId = routeProfile.id,
            stopId = "jayachamarajapura",
            reporterName = "Ravi",
            type = PingType.BUS_PASSED,
            crowding = CrowdingLevel.NORMAL,
            note = "Morning ordinary bus crossed the stand.",
            timestampMillis = now - 9 * 60_000L,
            reliabilityScore = 91
        )
    )

    private fun seedAlerts(now: Long): List<TransitAlert> = listOf(
        TransitAlert(
            id = "seed-road-work-haranahalli",
            routeId = routeProfile.id,
            stopId = "haranahalli",
            title = "Slow patch near Haranahalli",
            body = "Two riders reported a rough shoulder near the Haranahalli approach. Expect a small delay if the bus is full.",
            severity = AlertSeverity.DELAY,
            source = "Community verified",
            reportedAtMillis = now - 41 * 60_000L,
            verifiedVotes = 2
        )
    )
}
