package com.mindmatrix.gramayatri.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.data.model.RouteStop

@Composable
fun StopPicker(
    stops: List<RouteStop>,
    selectedStopId: String,
    onStopSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp)
    ) {
        items(stops, key = { it.id }) { stop ->
            ChoiceChip(
                title = stop.name,
                subtitle = "${stop.kmFromStart} km",
                selected = stop.id == selectedStopId,
                onClick = { onStopSelected(stop.id) }
            )
        }
    }
}
