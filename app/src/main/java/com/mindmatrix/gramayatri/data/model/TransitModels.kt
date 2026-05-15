package com.mindmatrix.gramayatri.data.model

enum class UserRequirement(
    val title: String,
    val subtitle: String,
    val priorityLabel: String
) {
    STUDENT(
        title = "Student",
        subtitle = "School and college morning trips",
        priorityLabel = "early warning"
    ),
    WORKER(
        title = "Worker",
        subtitle = "Daily wage and market commute",
        priorityLabel = "missed-wage risk"
    ),
    CARE(
        title = "Care visit",
        subtitle = "Clinic, pension, and family travel",
        priorityLabel = "reliable arrival"
    )
}

enum class PingType(val label: String) {
    BUS_PASSED("Bus passed me"),
    ON_BUS("I am on the bus")
}

enum class CrowdingLevel(val label: String, val delayMinutes: Int) {
    LIGHT("Light", 0),
    NORMAL("Normal", 1),
    FULL("Full", 4)
}

enum class AlertSeverity(val label: String) {
    INFO("Info"),
    DELAY("Delay"),
    CANCELLED("Cancelled"),
    ROAD_BLOCK("Road block")
}

enum class StopProgress {
    PASSED,
    NOW,
    UPCOMING,
    UNKNOWN
}

data class RouteStop(
    val id: String,
    val name: String,
    val district: String,
    val kmFromStart: Double,
    val segmentMinutesFromPrevious: Int,
    val villageNeed: String
)

data class ResearchSource(
    val title: String,
    val url: String
)

data class RouteProfile(
    val id: String,
    val title: String,
    val subtitle: String,
    val direction: String,
    val totalKm: Double,
    val scheduledStartHour: Int,
    val scheduledStartMinute: Int,
    val defaultStopId: String,
    val stops: List<RouteStop>,
    val sources: List<ResearchSource>
) {
    fun stopById(stopId: String): RouteStop? = stops.firstOrNull { it.id == stopId }

    fun indexOf(stopId: String): Int = stops.indexOfFirst { it.id == stopId }

    fun cumulativeMinutesTo(index: Int): Int {
        if (index <= 0) return 0
        return stops.take(index + 1).sumOf { it.segmentMinutesFromPrevious }
    }

    fun travelMinutesBetween(fromIndex: Int, toIndex: Int): Int {
        if (fromIndex == toIndex) return 0
        val start = minOf(fromIndex, toIndex) + 1
        val end = maxOf(fromIndex, toIndex)
        val minutes = stops.subList(start, end + 1).sumOf { it.segmentMinutesFromPrevious }
        return if (toIndex > fromIndex) minutes else -minutes
    }
}

data class BusPing(
    val id: String,
    val routeId: String,
    val stopId: String,
    val reporterName: String,
    val type: PingType,
    val crowding: CrowdingLevel,
    val note: String,
    val timestampMillis: Long,
    val reliabilityScore: Int
)

data class EtaPrediction(
    val stop: RouteStop,
    val etaMillis: Long?,
    val minutesFromNow: Int?,
    val confidence: Int,
    val progress: StopProgress,
    val source: String,
    val sourceType: String
)

data class TransitAlert(
    val id: String,
    val routeId: String,
    val stopId: String,
    val title: String,
    val body: String,
    val severity: AlertSeverity,
    val source: String,
    val reportedAtMillis: Long,
    val verifiedVotes: Int
)

data class AiBrief(
    val headline: String,
    val body: String,
    val confidenceLabel: String
)
