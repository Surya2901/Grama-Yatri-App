package com.mindmatrix.gramayatri.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.data.model.CrowdingLevel
import com.mindmatrix.gramayatri.data.model.PingType
import com.mindmatrix.gramayatri.ui.components.ChoiceChip
import com.mindmatrix.gramayatri.ui.components.StopPicker
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText
import com.mindmatrix.gramayatri.ui.theme.TransitYellow
import com.mindmatrix.gramayatri.viewmodel.GramaYatriUiState

@Composable
fun PingScreen(
    state: GramaYatriUiState,
    onBack: () -> Unit,
    onSubmitPing: (String, PingType, CrowdingLevel, String, String) -> Unit,
    onSubmitted: () -> Unit
) {
    var selectedStopId by remember(state.route.id) { mutableStateOf(state.selectedStopId) }
    var pingType by remember { mutableStateOf(PingType.BUS_PASSED) }
    var crowding by remember { mutableStateOf(CrowdingLevel.NORMAL) }
    var reporter by remember { mutableStateOf("Ravi") }
    var note by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Bus ping", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            TicketStub(
                routeTitle = state.route.title,
                selectedStop = state.route.stopById(selectedStopId)?.name ?: state.selectedStop.name,
                syncMode = state.syncMode
            )

            SectionTitle("Stop")
            StopPicker(
                stops = state.route.stops,
                selectedStopId = selectedStopId,
                onStopSelected = { selectedStopId = it }
            )

            SectionTitle("Ping type")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PingType.entries.forEach { type ->
                    ChoiceChip(
                        modifier = Modifier.weight(1f),
                        title = type.label,
                        selected = type == pingType,
                        onClick = { pingType = type }
                    )
                }
            }

            SectionTitle("Crowding")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CrowdingLevel.entries.forEach { level ->
                    ChoiceChip(
                        modifier = Modifier.weight(1f),
                        title = level.label,
                        subtitle = if (level.delayMinutes == 0) "no delay" else "+${level.delayMinutes} min",
                        selected = level == crowding,
                        onClick = { crowding = level }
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
                value = note,
                onValueChange = { note = it },
                label = { Text("Note") },
                minLines = 2
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = LeafGreen),
                onClick = {
                    onSubmitPing(selectedStopId, pingType, crowding, reporter, note)
                    onSubmitted()
                }
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Text(
                    modifier = Modifier.padding(start = 8.dp),
                    text = "Submit ping",
                    color = MaterialTheme.colors.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack
            ) {
                Icon(Icons.Filled.DirectionsBus, contentDescription = null)
                Text(
                    modifier = Modifier.padding(start = 8.dp),
                    text = "Back to route"
                )
            }
        }
    }
}

@Composable
private fun TicketStub(
    routeTitle: String,
    selectedStop: String,
    syncMode: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        backgroundColor = TransitYellow.copy(alpha = 0.28f),
        elevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Village bus report",
                style = MaterialTheme.typography.h6,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = routeTitle,
                style = MaterialTheme.typography.body2,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(12.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
            ) {
                drawLine(
                    color = Color(0xFF9B7B1F),
                    start = Offset.Zero,
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Stop",
                        style = MaterialTheme.typography.caption,
                        color = MutedText
                    )
                    Text(
                        text = selectedStop,
                        style = MaterialTheme.typography.subtitle1,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column {
                    Text(
                        text = "Mode",
                        style = MaterialTheme.typography.caption,
                        color = MutedText
                    )
                    Text(
                        text = syncMode,
                        style = MaterialTheme.typography.subtitle2,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.subtitle1,
        fontWeight = FontWeight.Bold
    )
}
