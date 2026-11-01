package com.example.laporkampus.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.White

@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {

    val state by viewModel.uiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }

    // Isi form setelah data profil berhasil dimuat.
    LaunchedEffect(state.profile) {
        state.profile?.let { profile ->
            nama = profile.nama
            nim = profile.nim
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        AppTopBar(
            title = "Edit Profil",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {

            Text(
                text = "Informasi Pribadi",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Perbarui informasi profil yang digunakan dalam laporan fasilitas kampus.",
                color = Color(0xFF6B7A80),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(24.dp))

            AppTextField(
                label = "Nama Lengkap",
                value = nama,
                onChange = {
                    nama = it
                    viewModel.clearMessage()
                },
                placeholder = "Nama lengkap"
            )

            Spacer(Modifier.height(16.dp))

            AppTextField(
                label = "NIM",
                value = nim,
                onChange = {
                    nim = it.filter { char -> char.isDigit() }
                        .take(20)

                    viewModel.clearMessage()
                },
                placeholder = "Nomor induk mahasiswa"
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Email",
                style = MaterialTheme.typography.labelLarge
            )

            Text(
                text = state.profile?.email ?: "-",
                modifier = Modifier.padding(top = 8.dp),
                color = Color(0xFF6B7A80)
            )

            Spacer(Modifier.height(8.dp))

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage!!,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(Modifier.height(12.dp))
            }

            PrimaryButton(
                text = "Simpan Perubahan",
                onClick = {
                    viewModel.updateProfile(
                        nama = nama,
                        nim = nim,
                        onSuccess = onSaved
                    )
                },
                loading = state.isSaving,
                enabled = !state.isSaving
            )
        }
    }
}