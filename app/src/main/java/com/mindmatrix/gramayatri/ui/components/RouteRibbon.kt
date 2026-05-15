package com.mindmatrix.gramayatri.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.data.model.RouteStop
import com.mindmatrix.gramayatri.ui.theme.FieldGreen
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText
import com.mindmatrix.gramayatri.ui.theme.TransitYellow

@Composable
fun RouteRibbon(
    stops: List<RouteStop>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            val startX = 22.dp.toPx()
            val endX = size.width - 22.dp.toPx()
            val y = size.height / 2f
            drawLine(
                color = FieldGreen.copy(alpha = 0.35f),
                start = Offset(startX, y),
                end = Offset(endX, y),
                strokeWidth = 9.dp.toPx(),
                cap = StrokeCap.Round
            )
            stops.forEachIndexed { index, _ ->
                val fraction = if (stops.lastIndex == 0) 0f else index / stops.lastIndex.toFloat()
                val x = startX + (endX - startX) * fraction
                drawCircle(
                    color = if (index == 0 || index == stops.lastIndex) TransitYellow else LeafGreen,
                    radius = if (index == 0 || index == stops.lastIndex) 7.dp.toPx() else 5.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stops.firstOrNull()?.name.orEmpty(),
                style = MaterialTheme.typography.caption,
                color = MutedText
            )
            Text(
                text = stops.lastOrNull()?.name.orEmpty(),
                style = MaterialTheme.typography.caption,
                color = MutedText
            )
        }
    }
}
