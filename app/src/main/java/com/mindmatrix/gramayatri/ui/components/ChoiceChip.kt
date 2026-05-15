package com.mindmatrix.gramayatri.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText

@Composable
fun ChoiceChip(
    title: String,
    modifier: Modifier = Modifier,
    selected: Boolean,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    val background = if (selected) LeafGreen else MaterialTheme.colors.surface
    val contentColor = if (selected) Color.White else MaterialTheme.colors.onSurface
    val secondaryColor = if (selected) Color.White.copy(alpha = 0.8f) else MutedText
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = background,
        border = BorderStroke(1.dp, if (selected) LeafGreen else Color(0xFFD8DDD6)),
        elevation = if (selected) 3.dp else 0.dp
    ) {
        Column(modifier = Modifier.padding(PaddingValues(horizontal = 14.dp, vertical = 10.dp))) {
            Text(
                text = title,
                color = contentColor,
                style = MaterialTheme.typography.body2,
                fontWeight = FontWeight.SemiBold
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = secondaryColor,
                    style = MaterialTheme.typography.caption
                )
            }
        }
    }
}
