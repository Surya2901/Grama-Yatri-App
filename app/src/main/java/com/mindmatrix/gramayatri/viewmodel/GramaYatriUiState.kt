package com.mindmatrix.gramayatri.viewmodel

import com.mindmatrix.gramayatri.data.model.AiBrief
import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.EtaPrediction
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.RouteStop
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.data.model.UserRequirement
import com.mindmatrix.gramayatri.data.source.RealRuralRouteData

data class UserSelection(
    val stopId: String,
    val requirement: UserRequirement
)

data class GramaYatriUiState(
    val route: RouteProfile = RealRuralRouteData.sh102Route,
    val selectedStopId: String = RealRuralRouteData.sh102Route.defaultStopId,
    val selectedRequirement: UserRequirement = UserRequirement.STUDENT,
    val selectedStop: RouteStop = RealRuralRouteData.sh102Route.stopById(
        RealRuralRouteData.sh102Route.defaultStopId
    ) ?: RealRuralRouteData.sh102Route.stops.first(),
    val selectedPrediction: EtaPrediction? = null,
    val predictions: List<EtaPrediction> = emptyList(),
    val pings: List<BusPing> = emptyList(),
    val alerts: List<TransitAlert> = emptyList(),
    val aiBrief: AiBrief = AiBrief(
        headline = "Waiting for route signal",
        body = "Community pings will shape the live timetable.",
        confidenceLabel = "No ping yet"
    ),
    val nowMillis: Long = System.currentTimeMillis(),
    val isAiRefreshing: Boolean = false,
    val syncMode: String = "Offline demo"
)
