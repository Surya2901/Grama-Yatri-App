package com.mindmatrix.gramayatri.ai

import com.mindmatrix.gramayatri.data.model.AiBrief
import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.EtaPrediction
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.RouteStop
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.model.UserRequirement

interface EtaAdvisor {
    suspend fun buildBrief(
        route: RouteProfile,
        requirement: UserRequirement,
        selectedStop: RouteStop,
        pings: List<BusPing>,
        predictions: List<EtaPrediction>,
        alerts: List<TransitAlert>
    ): AiBrief

    suspend fun rewriteAlert(
        rawText: String,
        stop: RouteStop,
        severity: AlertSeverity
    ): String
}
