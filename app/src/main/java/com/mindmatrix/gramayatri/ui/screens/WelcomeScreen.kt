package com.mindmatrix.gramayatri.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.gramayatri.data.model.UserRequirement
import com.mindmatrix.gramayatri.ui.components.ChoiceChip
import com.mindmatrix.gramayatri.ui.components.RouteRibbon
import com.mindmatrix.gramayatri.ui.theme.LeafGreen
import com.mindmatrix.gramayatri.ui.theme.MutedText
import com.mindmatrix.gramayatri.viewmodel.GramaYatriUiState

@Composable
fun WelcomeScreen(
    state: GramaYatriUiState,
    onRequirementSelected: (UserRequirement) -> Unit,
    onContinue: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Grama-Yatri",
                    style = MaterialTheme.typography.h3,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colors.primary,
                    letterSpacing = (-1).sp
                )
                Text(
                    text = state.route.subtitle,
                    style = MaterialTheme.typography.subtitle1,
                    color = MutedText,
                    lineHeight = 22.sp
                )
                Spacer(modifier = Modifier.height(28.dp))
                RouteRibbon(stops = state.route.stops)
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "Passenger need",
                    style = MaterialTheme.typography.h6,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    UserRequirement.entries.forEach { requirement ->
                        ChoiceChip(
                            modifier = Modifier.fillMaxWidth(),
                            title = requirement.title,
                            subtitle = requirement.subtitle,
                            selected = requirement == state.selectedRequirement,
                            onClick = { onRequirementSelected(requirement) }
                        )
                    }
                }
            }
            Column {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(backgroundColor = LeafGreen),
                    onClick = onContinue
                ) {
                    Icon(
                        imageVector = Icons.Filled.DirectionsBus,
                        contentDescription = null
                    )
                    Text(
                        modifier = Modifier.padding(start = 10.dp),
                        text = "Open live route",
                        color = MaterialTheme.colors.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
