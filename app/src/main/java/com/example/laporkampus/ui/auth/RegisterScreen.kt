package com.example.laporkampus.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.Ink
import com.example.laporkampus.ui.theme.Primary
import com.example.laporkampus.ui.theme.White
import androidx.compose.foundation.clickable

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onRegisterSuccess: (UserProfile) -> Unit,
    onLoginClick: () -> Unit
) {

    var nama by remember { mutableStateOf("") }
    var nim by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        AppTopBar(
            title = "Daftar Akun",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Buat akun mahasiswa",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Ink
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Lengkapi informasi berikut untuk mulai menggunakan LaporKampus.",
                color = Color(0xFF6B7A80),
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(24.dp))

            AppTextField(
                label = "Nama Lengkap",
                value = nama,
                onChange = {
                    nama = it
                    viewModel.clearMessage()
                },
                placeholder = "Nama sesuai identitas"
            )

            Spacer(Modifier.height(15.dp))

            AppTextField(
                label = "NIM",
                value = nim,
                onChange = {
                    // NIM hanya menerima angka dan panjang maksimum 20.
                    nim = it.filter { char -> char.isDigit() }
                        .take(20)

                    viewModel.clearMessage()
                },
                placeholder = "Masukkan NIM"
            )

            Spacer(Modifier.height(15.dp))

            AppTextField(
                label = "Email Kampus",
                value = email,
                onChange = {
                    email = it
                    viewModel.clearMessage()
                },
                placeholder = "nama@kampus.ac.id"
            )

            Spacer(Modifier.height(15.dp))

            AppTextField(
                label = "Password",
                value = password,
                onChange = {
                    password = it
                    viewModel.clearMessage()
                },
                placeholder = "Minimal 6 karakter",
                isPassword = true
            )

            Spacer(Modifier.height(15.dp))

            AppTextField(
                label = "Konfirmasi Password",
                value = confirmPassword,
                onChange = {
                    confirmPassword = it
                    viewModel.clearMessage()
                },
                placeholder = "Ulangi password",
                isPassword = true
            )

            Spacer(Modifier.height(20.dp))

            if (state.errorMessage != null) {

                AuthMessage(
                    message = state.errorMessage!!,
                    isError = true
                )

                Spacer(Modifier.height(12.dp))
            }

            if (state.successMessage != null) {

                AuthMessage(
                    message = state.successMessage!!,
                    isError = false
                )

                Spacer(Modifier.height(12.dp))
            }

            PrimaryButton(
                text = "Daftar",
                onClick = {
                    viewModel.register(
                        nama = nama,
                        nim = nim,
                        email = email,
                        password = password,
                        confirmPassword = confirmPassword,
                        onSuccess = onRegisterSuccess
                    )
                },
                loading = state.isLoading,
                enabled = !state.isLoading
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Sudah punya akun? ",
                    color = Color(0xFF6B7A80),
                    fontSize = 12.sp
                )

                Text(
                    text = "Masuk",
                    color = Primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        onLoginClick()
                    }
                )
            }
        }
    }
}