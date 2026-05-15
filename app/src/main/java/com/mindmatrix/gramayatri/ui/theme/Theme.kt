package com.mindmatrix.gramayatri.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Shapes
import androidx.compose.material.Typography
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GramaColors = lightColors(
    primary = ForestGreen,
    primaryVariant = NightGreen,
    secondary = SunnyGold,
    secondaryVariant = SkyBlue,
    background = SoftGray,
    surface = PureWhite,
    error = AlertRed,
    onPrimary = PureWhite,
    onSecondary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onError = PureWhite
)

private val GramaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun GramaYatriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = GramaColors,
        typography = Typography(),
        shapes = GramaShapes,
        content = content
    )
}
