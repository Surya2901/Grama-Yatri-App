package com.mindmatrix.gramayatri.domain

import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.CrowdingLevel
import com.mindmatrix.gramayatri.data.model.PingType
import com.mindmatrix.gramayatri.data.model.StopProgress
import com.mindmatrix.gramayatri.data.source.RealRuralRouteData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EtaCalculatorTest {
    private val route = RealRuralRouteData.sh102Route

    @Test
    fun pingAtJayachamarajapuraPredictsArsikereSegment() {
        val now = 1_700_000_000_000L
        val ping = BusPing(
            id = "test-ping",
            routeId = route.id,
            stopId = "jayachamarajapura",
            reporterName = "Ravi",
            type = PingType.BUS_PASSED,
            crowding = CrowdingLevel.LIGHT,
            note = "",
            timestampMillis = now,
            reliabilityScore = 91
        )

        val predictions = EtaCalculator.calculate(route, ping, now)
        val arsikere = predictions.first { it.stop.id == "arsikere" }

        assertEquals(52, arsikere.minutesFromNow)
        assertEquals(StopProgress.UPCOMING, arsikere.progress)
        assertTrue(arsikere.confidence in 80..91)
    }

    @Test
    fun latestPingMarksEarlierStopsAsPassed() {
        val now = 1_700_000_000_000L
        val ping = BusPing(
            id = "test-ping",
            routeId = route.id,
            stopId = "shantigrama",
            reporterName = "Lakshmi",
            type = PingType.ON_BUS,
            crowding = CrowdingLevel.NORMAL,
            note = "",
            timestampMillis = now,
            reliabilityScore = 86
        )

        val predictions = EtaCalculator.calculate(route, ping, now)

        assertEquals(StopProgress.PASSED, predictions.first { it.stop.id == "haranahalli" }.progress)
        assertEquals(StopProgress.NOW, predictions.first { it.stop.id == "shantigrama" }.progress)
        assertEquals(StopProgress.UPCOMING, predictions.first { it.stop.id == "hariharapura" }.progress)
    }
}
