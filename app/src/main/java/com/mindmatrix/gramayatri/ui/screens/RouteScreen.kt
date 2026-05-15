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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.ui.components.StatusPill
import com.mindmatrix.gramayatri.ui.components.TimelineItem
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.SkyBlue
import com.mindmatrix.gramayatri.util.TimeText
import com.mindmatrix.gramayatri.viewmodel.GramaYatriUiState

@Composable
fun RouteScreen(
    state: GramaYatriUiState,
    onBack: () -> Unit,
    onPing: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Route timeline", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = onPing,
                        colors = ButtonDefaults.buttonColors(backgroundColor = LeafGreen)
                    ) {
                        Icon(Icons.Filled.DirectionsBus, contentDescription = null)
                        Text(
                            modifier = Modifier.padding(start = 8.dp),
                            text = "Ping",
                            color = MaterialTheme.colors.onPrimary
                        )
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
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            item {
                RouteLogHeader(state = state)
            }
            itemsIndexed(
                items = state.predictions,
                key = { _, prediction -> prediction.stop.id }
            ) { index, prediction ->
                TimelineItem(
                    prediction = prediction,
                    isLast = index == state.predictions.lastIndex
                )
            }
        }
    }
}

@Composable
private fun RouteLogHeader(state: GramaYatriUiState) {
    val latestPing = state.pings.maxByOrNull { it.timestampMillis }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = MaterialTheme.shapes.medium,
        backgroundColor = SkyBlue,
        elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Shared transit log",
                        style = MaterialTheme.typography.h6,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = state.route.direction,
                        style = MaterialTheme.typography.body2,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                }
                StatusPill(text = "${state.predictions.size} stops", color = Color.White)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = latestPing?.let {
                    "${it.reporterName} | ${it.type.label} | ${TimeText.ago(state.nowMillis, it.timestampMillis)}"
                } ?: "No community ping yet",
                style = MaterialTheme.typography.body2,
                color = Color.White
            )
        }
    }
}
