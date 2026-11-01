package com.example.laporkampus.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.util.NotificationPreferences
import com.example.laporkampus.ui.theme.White

@Composable
fun NotificationSettingsScreen(
    preferences: NotificationPreferences,
    onBack: () -> Unit
) {

    var enabled by remember {
        mutableStateOf(preferences.isEnabled())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        AppTopBar(
            title = "Pengaturan Notifikasi",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Notifikasi Status Laporan",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Terima pemberitahuan ketika status laporan berubah.",
                    color = Color(0xFF6B7A80),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Switch(
                checked = enabled,
                onCheckedChange = { newValue ->

                    enabled = newValue

                    preferences.setEnabled(newValue)
                }
            )
        }
    }
}