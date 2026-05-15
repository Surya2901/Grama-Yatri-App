package com.mindmatrix.gramayatri.ai

import com.mindmatrix.gramayatri.data.model.AiBrief
import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.EtaPrediction
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.RouteStop
import com.mindmatrix.gramayatri.data.model.StopProgress
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.model.UserRequirement
import com.mindmatrix.gramayatri.util.TimeText

class HeuristicEtaAdvisor : EtaAdvisor {
    override suspend fun buildBrief(
        route: RouteProfile,
        requirement: UserRequirement,
        selectedStop: RouteStop,
        pings: List<BusPing>,
        predictions: List<EtaPrediction>,
        alerts: List<TransitAlert>
    ): AiBrief {
        val selectedPrediction = predictions.firstOrNull { it.stop.id == selectedStop.id }
        val activeAlert = alerts.firstOrNull { it.stopId == selectedStop.id }
        val upcoming = predictions.firstOrNull { it.progress == StopProgress.UPCOMING }

        val headline = when {
            activeAlert?.severity == AlertSeverity.CANCELLED -> "Check before leaving"
            selectedPrediction?.minutesFromNow != null -> "${selectedStop.name}: ${TimeText.minutes(selectedPrediction.minutesFromNow)}"
            upcoming != null -> "${upcoming.stop.name}: ${TimeText.minutes(upcoming.minutesFromNow)}"
            else -> "Waiting for first village ping"
        }

        val body = when (requirement) {
            UserRequirement.STUDENT -> studentAdvice(selectedPrediction, activeAlert)
            UserRequirement.WORKER -> workerAdvice(selectedPrediction, activeAlert)
            UserRequirement.CARE -> careAdvice(selectedPrediction, activeAlert)
        }

        return AiBrief(
            headline = headline,
            body = body,
            confidenceLabel = selectedPrediction?.let { "${it.confidence}% confidence" }
                ?: "Baseline confidence"
        )
    }

    override suspend fun rewriteAlert(
        rawText: String,
        stop: RouteStop,
        severity: AlertSeverity
    ): String {
        val clean = rawText.trim().ifBlank { "Passenger reported a route update." }
        val prefix = when (severity) {
            AlertSeverity.INFO -> "Update at ${stop.name}:"
            AlertSeverity.DELAY -> "Delay near ${stop.name}:"
            AlertSeverity.CANCELLED -> "Possible cancellation for ${stop.name}:"
            AlertSeverity.ROAD_BLOCK -> "Road issue near ${stop.name}:"
        }
        return "$prefix $clean"
    }

    private fun studentAdvice(
        prediction: EtaPrediction?,
        alert: TransitAlert?
    ): String {
        if (alert != null) return "${alert.title}. Keep a backup ride ready for class timing."
        val minutes = prediction?.minutesFromNow
        return when {
            minutes == null -> "The bus has likely passed this stop. Check the next trip or ask a nearby passenger."
            minutes <= 8 -> "Leave now. This stop is inside the school-bell risk window."
            minutes <= 18 -> "Start walking to the stand and keep the phone reachable."
            else -> "You have a small buffer, but watch the next ping."
        }
    }

    private fun workerAdvice(
        prediction: EtaPrediction?,
        alert: TransitAlert?
    ): String {
        if (alert != null) return "${alert.title}. Wage-loss risk is higher on this segment today."
        val minutes = prediction?.minutesFromNow
        return when {
            minutes == null -> "The current bus is no longer reliable for this stop."
            minutes <= 10 -> "Move to the stop now to avoid the missed-bus gap."
            minutes <= 25 -> "Good window. Keep one neighbor ping visible before leaving work."
            else -> "Wait for a stronger community ping before spending time at the road."
        }
    }

    private fun careAdvice(
        prediction: EtaPrediction?,
        alert: TransitAlert?
    ): String {
        if (alert != null) return "${alert.title}. Travel with extra buffer for clinic or family visits."
        val minutes = prediction?.minutesFromNow
        return when {
            minutes == null -> "This bus appears past the selected village."
            minutes <= 12 -> "Go now and choose the safest waiting side of the road."
            minutes <= 30 -> "Comfortable buffer. Recheck after the next village report."
            else -> "No rush yet. Save data and watch for the next ping."
        }
    }
}
