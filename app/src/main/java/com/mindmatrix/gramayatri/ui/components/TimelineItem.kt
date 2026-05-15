package com.mindmatrix.gramayatri.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.data.model.EtaPrediction
import com.mindmatrix.gramayatri.data.model.StopProgress
import com.mindmatrix.gramayatri.ui.theme.AlertRed
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText
import com.mindmatrix.gramayatri.ui.theme.SkyBlue
import com.mindmatrix.gramayatri.ui.theme.TransitYellow
import com.mindmatrix.gramayatri.util.TimeText

@Composable
fun TimelineItem(
    prediction: EtaPrediction,
    isLast: Boolean,
    modifier: Modifier = Modifier
) {
    val statusColor = when (prediction.progress) {
        StopProgress.PASSED -> MutedText
        StopProgress.NOW -> TransitYellow
        StopProgress.UPCOMING -> LeafGreen
        StopProgress.UNKNOWN -> SkyBlue
    }
    Row(modifier = modifier.fillMaxWidth()) {
        TimelineMarker(color = statusColor, isLast = isLast)
        Card(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 10.dp),
            elevation = 1.dp,
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prediction.stop.name,
                            style = MaterialTheme.typography.subtitle1,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${prediction.stop.district} district",
                            style = MaterialTheme.typography.caption,
                            color = MutedText
                        )
                    }
                    StatusPill(
                        text = TimeText.minutes(prediction.minutesFromNow),
                        color = if (prediction.progress == StopProgress.PASSED) AlertRed else statusColor
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${TimeText.eta(prediction.etaMillis)} | ${prediction.confidence}% | ${prediction.source}",
                    style = MaterialTheme.typography.body2,
                    color = MutedText
                )
                Text(
                    text = prediction.stop.villageNeed,
                    style = MaterialTheme.typography.caption,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
private fun TimelineMarker(
    color: Color,
    isLast: Boolean
) {
    Canvas(
        modifier = Modifier
            .width(28.dp)
            .height(if (isLast) 84.dp else 124.dp)
    ) {
        val centerX = size.width / 2f
        val radius = 6.dp.toPx()
        drawCircle(color = color, radius = radius, center = Offset(centerX, 19.dp.toPx()))
        if (!isLast) {
            drawLine(
                color = color.copy(alpha = 0.25f),
                start = Offset(centerX, 28.dp.toPx()),
                end = Offset(centerX, size.height),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}
