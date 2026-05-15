package com.mindmatrix.gramayatri.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.data.model.AlertSeverity
import com.mindmatrix.gramayatri.data.model.TransitAlert
import com.mindmatrix.gramayatri.ui.components.ChoiceChip
import com.mindmatrix.gramayatri.ui.components.StatusPill
import com.mindmatrix.gramayatri.ui.components.StopPicker
import com.mindmatrix.gramayatri.ui.theme.AlertRed
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText
import com.mindmatrix.gramayatri.ui.theme.SkyBlue
import com.mindmatrix.gramayatri.ui.theme.TransitYellow
import com.mindmatrix.gramayatri.util.TimeText
import com.mindmatrix.gramayatri.viewmodel.GramaYatriUiState

@Composable
fun AlertsScreen(
    state: GramaYatriUiState,
    onBack: () -> Unit,
    onSubmitAlert: (String, AlertSeverity, String, String) -> Unit
) {
    var selectedStopId by remember(state.route.id) { mutableStateOf(state.selectedStopId) }
    var severity by remember { mutableStateOf(AlertSeverity.DELAY) }
    var reporter by remember { mutableStateOf("Ravi") }
    var message by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Community alerts", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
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
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BulletinHeader(state = state)
            }
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    backgroundColor = SkyBlue.copy(alpha = 0.08f),
                    elevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Post alert",
                            style = MaterialTheme.typography.subtitle1,
                            fontWeight = FontWeight.Bold
                        )
                        StopPicker(
                            stops = state.route.stops,
                            selectedStopId = selectedStopId,
                            onStopSelected = { selectedStopId = it }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AlertSeverity.entries.forEach { item ->
                                ChoiceChip(
                                    modifier = Modifier.weight(1f),
                                    title = item.label,
                                    selected = item == severity,
                                    onClick = { severity = item }
                                )
                            }
                        }
                        TextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = reporter,
                            onValueChange = { reporter = it },
                            label = { Text("Reporter") },
                            singleLine = true
                        )
                        TextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Message") },
                            minLines = 2
                        )
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = LeafGreen),
                            onClick = {
                                onSubmitAlert(selectedStopId, severity, message, reporter)
                                message = ""
                            }
                        ) {
                            Icon(Icons.Filled.AddAlert, contentDescription = null)
                            Text(
                                modifier = Modifier.padding(start = 8.dp),
                                text = if (state.isAiRefreshing) "Formatting" else "Submit alert",
                                color = MaterialTheme.colors.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            items(state.alerts, key = { it.id }) { alert ->
                AlertCard(alert = alert, nowMillis = state.nowMillis)
            }

            item {
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onBack
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null)
                    Text(
                        modifier = Modifier.padding(start = 8.dp),
                        text = "Back"
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertCard(
    alert: TransitAlert,
    nowMillis: Long
) {
    Card(shape = MaterialTheme.shapes.medium, elevation = 1.dp) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(alertColor(alert.severity))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = alert.title,
                        style = MaterialTheme.typography.subtitle1,
                        fontWeight = FontWeight.Bold
                    )
                    StatusPill(text = alert.severity.label, color = alertColor(alert.severity))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = alert.body,
                    style = MaterialTheme.typography.body2,
                    color = MutedText
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${alert.source} | ${TimeText.ago(nowMillis, alert.reportedAtMillis)} | ${alert.verifiedVotes} votes",
                    style = MaterialTheme.typography.caption,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun BulletinHeader(state: GramaYatriUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        backgroundColor = TransitYellow.copy(alpha = 0.32f),
        elevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Village bulletin",
                style = MaterialTheme.typography.h6,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${state.alerts.size} reports on ${state.route.direction}",
                style = MaterialTheme.typography.body2,
                color = MutedText
            )
        }
    }
}

private fun alertColor(severity: AlertSeverity): Color = when (severity) {
    AlertSeverity.INFO -> SkyBlue
    AlertSeverity.DELAY -> TransitYellow
    AlertSeverity.CANCELLED -> AlertRed
    AlertSeverity.ROAD_BLOCK -> AlertRed
}
