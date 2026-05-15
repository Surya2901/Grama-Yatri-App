package com.mindmatrix.gramayatri.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.ui.components.RouteRibbon
import com.mindmatrix.gramayatri.ui.components.StatusPill
import com.mindmatrix.gramayatri.ui.components.StopPicker
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText
import com.mindmatrix.gramayatri.ui.theme.SkyBlue
import com.mindmatrix.gramayatri.ui.theme.TransitYellow
import com.mindmatrix.gramayatri.util.TimeText
import com.mindmatrix.gramayatri.viewmodel.GramaYatriUiState

@Composable
fun HomeScreen(
    state: GramaYatriUiState,
    onSelectStop: (String) -> Unit,
    onOpenRoute: () -> Unit,
    onOpenPing: () -> Unit,
    onOpenAlerts: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Grama-Yatri", fontWeight = FontWeight.Bold)
                        Text(
                            text = state.syncMode,
                            style = MaterialTheme.typography.caption
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAlerts) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Alerts")
                    }
                },
                backgroundColor = MaterialTheme.colors.background,
                elevation = 0.dp
            )
        },
        backgroundColor = MaterialTheme.colors.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    elevation = 4.dp,
                    backgroundColor = MaterialTheme.colors.surface
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.route.title,
                                    style = MaterialTheme.typography.h6,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = state.route.direction,
                                    style = MaterialTheme.typography.body2,
                                    color = MutedText
                                )
                            }
                            StatusPill(
                                text = "${state.route.totalKm} km",
                                color = SkyBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        RouteRibbon(stops = state.route.stops)
                    }
                }
            }

            item {
                StopPicker(
                    stops = state.route.stops,
                    selectedStopId = state.selectedStopId,
                    onStopSelected = onSelectStop
                )
            }

            item {
                EtaCard(state = state)
            }

            item {
                AiBriefCard(state = state)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = onOpenPing,
                        colors = ButtonDefaults.buttonColors(backgroundColor = LeafGreen)
                    ) {
                        Icon(Icons.Filled.DirectionsBus, contentDescription = null)
                        Text(
                            modifier = Modifier.padding(start = 8.dp),
                            text = "Ping",
                            color = MaterialTheme.colors.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = onOpenRoute
                    ) {
                        Icon(Icons.Filled.Map, contentDescription = null)
                        Text(
                            modifier = Modifier.padding(start = 8.dp),
                            text = "Timeline",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenAlerts
                ) {
                    Icon(Icons.Filled.AddAlert, contentDescription = null)
                    Text(
                        modifier = Modifier.padding(start = 8.dp),
                        text = "Post alert",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun EtaCard(state: GramaYatriUiState) {
    val prediction = state.selectedPrediction
    Card(
        shape = MaterialTheme.shapes.medium,
        elevation = 8.dp,
        backgroundColor = MaterialTheme.colors.primary
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = state.selectedStop.name,
                style = MaterialTheme.typography.subtitle1,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = TimeText.minutes(prediction?.minutesFromNow),
                        style = MaterialTheme.typography.h4,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = TimeText.eta(prediction?.etaMillis),
                        style = MaterialTheme.typography.body2,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                StatusPill(
                    text = prediction?.let { "${it.confidence}%" } ?: "54%",
                    color = TransitYellow
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = prediction?.source ?: "Scheduled baseline",
                style = MaterialTheme.typography.caption,
                color = Color.White.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun AiBriefCard(state: GramaYatriUiState) {
    Card(
        shape = MaterialTheme.shapes.medium,
        elevation = 3.dp,
        backgroundColor = MaterialTheme.colors.surface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.aiBrief.headline,
                    style = MaterialTheme.typography.subtitle1,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(
                    text = if (state.isAiRefreshing) "AI" else state.selectedRequirement.priorityLabel,
                    color = LeafGreen
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.aiBrief.body,
                style = MaterialTheme.typography.body2,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.aiBrief.confidenceLabel,
                style = MaterialTheme.typography.caption,
                color = MutedText
            )
        }
    }
}
