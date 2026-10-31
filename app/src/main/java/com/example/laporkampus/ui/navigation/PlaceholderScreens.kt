package com.example.laporkampus.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.Gray
import com.example.laporkampus.ui.theme.Ink

data class PlaceholderAction(
    val label: String,
    val onClick: () -> Unit
)

@Composable
fun FeaturePlaceholderScreen(
    title: String,
    description: String,
    actions: List<PlaceholderAction> = emptyList()
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Icon(
            imageVector = Icons.Outlined.Construction,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Ink
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = Gray
        )

        Spacer(Modifier.height(24.dp))

        actions.forEach { action ->

            PrimaryButton(
                text = action.label,
                onClick = action.onClick,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    }
}