package com.mindmatrix.gramayatri.data.repository

import com.mindmatrix.gramayatri.data.model.BusPing
import com.mindmatrix.gramayatri.data.model.RouteProfile
import com.mindmatrix.gramayatri.data.model.TransitAlert
import kotlinx.coroutines.flow.StateFlow

interface TransitRepository {
    val route: StateFlow<RouteProfile>
    val pings: StateFlow<List<BusPing>>
    val alerts: StateFlow<List<TransitAlert>>

    suspend fun submitPing(ping: BusPing)

    suspend fun submitAlert(alert: TransitAlert)
}
