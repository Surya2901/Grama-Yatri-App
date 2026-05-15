package com.mindmatrix.gramayatri.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.CrowdingLevel
import com.mindmatrix.gramayatri.data.model.PingType
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.source.RealRuralRouteData
import kotlinx.coroutines.flow.StateFlow

class FirebaseTransitRepository(
    databaseUrl: String,
    private val delegate: InMemoryTransitRepository = InMemoryTransitRepository()
) : TransitRepository {
    private val routeProfile = RealRuralRouteData.sh102Route
    private val root = FirebaseDatabase
        .getInstance(databaseUrl)
        .reference
        .child("routes")
        .child(routeProfile.id)

    override val route: StateFlow<RouteProfile> = delegate.route
    override val pings: StateFlow<List<BusPing>> = delegate.pings
    override val alerts: StateFlow<List<TransitAlert>> = delegate.alerts

    init {
        root.child("metadata").setValue(routeProfile.toFirebaseMap())
        attachPingListener()
        attachAlertListener()
    }

    override suspend fun submitPing(ping: BusPing) {
        delegate.submitPing(ping)
        root.child("pings").child(ping.id).setValue(ping.toFirebaseMap())
    }

    override suspend fun submitAlert(alert: TransitAlert) {
        delegate.submitAlert(alert)
        root.child("alerts").child(alert.id).setValue(alert.toFirebaseMap())
    }

    private fun attachPingListener() {
        root.child("pings").limitToLast(40).addValueEventListener(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val remotePings = snapshot.children.mapNotNull { it.toBusPing() }
                    delegate.replacePings(remotePings)
                }

                override fun onCancelled(error: DatabaseError) = Unit
            }
        )
    }

    private fun attachAlertListener() {
        root.child("alerts").limitToLast(40).addValueEventListener(
            object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val remoteAlerts = snapshot.children.mapNotNull { it.toTransitAlert() }
                    delegate.replaceAlerts(remoteAlerts)
                }

                override fun onCancelled(error: DatabaseError) = Unit
            }
        )
    }

    private fun RouteProfile.toFirebaseMap(): Map<String, Any> = mapOf(
        "title" to title,
        "subtitle" to subtitle,
        "direction" to direction,
        "totalKm" to totalKm,
        "stops" to stops.map {
            mapOf(
                "id" to it.id,
                "name" to it.name,
                "district" to it.district,
                "kmFromStart" to it.kmFromStart,
                "segmentMinutesFromPrevious" to it.segmentMinutesFromPrevious,
                "villageNeed" to it.villageNeed
            )
        }
    )

    private fun BusPing.toFirebaseMap(): Map<String, Any> = mapOf(
        "id" to id,
        "routeId" to routeId,
        "stopId" to stopId,
        "reporterName" to reporterName,
        "type" to type.name,
        "crowding" to crowding.name,
        "note" to note,
        "timestampMillis" to timestampMillis,
        "reliabilityScore" to reliabilityScore
    )

    private fun TransitAlert.toFirebaseMap(): Map<String, Any> = mapOf(
        "id" to id,
        "routeId" to routeId,
        "stopId" to stopId,
        "title" to title,
        "body" to body,
        "severity" to severity.name,
        "source" to source,
        "reportedAtMillis" to reportedAtMillis,
        "verifiedVotes" to verifiedVotes
    )

    private fun DataSnapshot.toBusPing(): BusPing? {
        val stopId = stringChild("stopId") ?: return null
        return BusPing(
            id = stringChild("id") ?: key.orEmpty(),
            routeId = stringChild("routeId") ?: routeProfile.id,
            stopId = stopId,
            reporterName = stringChild("reporterName") ?: "Passenger",
            type = enumChild("type", PingType.BUS_PASSED),
            crowding = enumChild("crowding", CrowdingLevel.NORMAL),
            note = stringChild("note").orEmpty(),
            timestampMillis = longChild("timestampMillis") ?: System.currentTimeMillis(),
            reliabilityScore = (longChild("reliabilityScore") ?: 82L).toInt()
        )
    }

    private fun DataSnapshot.toTransitAlert(): TransitAlert? {
        val stopId = stringChild("stopId") ?: return null
        return TransitAlert(
            id = stringChild("id") ?: key.orEmpty(),
            routeId = stringChild("routeId") ?: routeProfile.id,
            stopId = stopId,
            title = stringChild("title") ?: "Community alert",
            body = stringChild("body").orEmpty(),
            severity = enumChild("severity", AlertSeverity.INFO),
            source = stringChild("source") ?: "Community report",
            reportedAtMillis = longChild("reportedAtMillis") ?: System.currentTimeMillis(),
            verifiedVotes = (longChild("verifiedVotes") ?: 0L).toInt()
        )
    }

    private fun DataSnapshot.stringChild(name: String): String? =
        child(name).getValue(String::class.java)

    private fun DataSnapshot.longChild(name: String): Long? =
        child(name).getValue(Long::class.java)

    private inline fun <reified T : Enum<T>> DataSnapshot.enumChild(
        name: String,
        default: T
    ): T = stringChild(name)
        ?.let { runCatching { enumValueOf<T>(it) }.getOrNull() }
        ?: default
}
