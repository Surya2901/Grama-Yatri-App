package com.mindmatrix.gramayatri.domain

import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.EtaPrediction
import com.mindmatrix.gramayatri.data.model.PingType
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.StopProgress
import java.util.Calendar
import kotlin.math.ceil
import kotlin.math.roundToInt

object EtaCalculator {
    private const val MILLIS_PER_MINUTE = 60_000L

    fun calculate(
        route: RouteProfile,
        latestPing: BusPing?,
        nowMillis: Long
    ): List<EtaPrediction> {
        if (latestPing == null || route.indexOf(latestPing.stopId) == -1) {
            return scheduledBaseline(route, nowMillis)
        }

        val pingIndex = route.indexOf(latestPing.stopId)
        val stalenessMinutes = ((nowMillis - latestPing.timestampMillis) / MILLIS_PER_MINUTE)
            .coerceAtLeast(0L)
            .toInt()

        return route.stops.mapIndexed { index, stop ->
            val travelMinutes = route.travelMinutesBetween(pingIndex, index)
            val crowdingDelay = if (index > pingIndex) latestPing.crowding.delayMinutes else 0
            val etaMillis = latestPing.timestampMillis + ((travelMinutes + crowdingDelay) * MILLIS_PER_MINUTE)
            val minutesFromNow = minutesFromNow(etaMillis, nowMillis)
            val progress = when {
                index < pingIndex -> StopProgress.PASSED
                index == pingIndex && latestPing.type == PingType.ON_BUS -> StopProgress.NOW
                etaMillis < nowMillis -> StopProgress.PASSED
                else -> StopProgress.UPCOMING
            }

            EtaPrediction(
                stop = stop,
                etaMillis = etaMillis,
                minutesFromNow = if (progress == StopProgress.UPCOMING) minutesFromNow else null,
                confidence = confidenceFor(
                    latestPing = latestPing,
                    minutesAhead = minutesFromNow.coerceAtLeast(0),
                    stalenessMinutes = stalenessMinutes
                ),
                progress = progress,
                source = "Reported by ${latestPing.reporterName}",
                sourceType = latestPing.type.label
            )
        }
    }

    private fun scheduledBaseline(route: RouteProfile, nowMillis: Long): List<EtaPrediction> {
        val startMillis = scheduledStartMillis(route, nowMillis)
        return route.stops.mapIndexed { index, stop ->
            val etaMillis = startMillis + route.cumulativeMinutesTo(index) * MILLIS_PER_MINUTE
            val minutesFromNow = minutesFromNow(etaMillis, nowMillis)
            EtaPrediction(
                stop = stop,
                etaMillis = etaMillis,
                minutesFromNow = if (etaMillis >= nowMillis) minutesFromNow else null,
                confidence = 54,
                progress = if (etaMillis < nowMillis) StopProgress.PASSED else StopProgress.UNKNOWN,
                source = "Scheduled baseline",
                sourceType = "No community ping yet"
            )
        }
    }

    private fun scheduledStartMillis(route: RouteProfile, nowMillis: Long): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, route.scheduledStartHour)
            set(Calendar.MINUTE, route.scheduledStartMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val routeEndMillis = calendar.timeInMillis +
            route.cumulativeMinutesTo(route.stops.lastIndex) * MILLIS_PER_MINUTE
        if (routeEndMillis < nowMillis) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    private fun minutesFromNow(etaMillis: Long, nowMillis: Long): Int {
        val delta = etaMillis - nowMillis
        return ceil(delta / MILLIS_PER_MINUTE.toDouble()).roundToInt()
    }

    private fun confidenceFor(
        latestPing: BusPing,
        minutesAhead: Int,
        stalenessMinutes: Int
    ): Int {
        val base = latestPing.reliabilityScore
        val distancePenalty = minutesAhead / 6
        val stalenessPenalty = stalenessMinutes / 3
        val crowdingPenalty = latestPing.crowding.delayMinutes
        return (base - distancePenalty - stalenessPenalty - crowdingPenalty)
            .coerceIn(42, 96)
    }
}
