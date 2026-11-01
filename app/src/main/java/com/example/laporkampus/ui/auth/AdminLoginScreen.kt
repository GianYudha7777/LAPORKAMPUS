package com.example.laporkampus.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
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

@Composable
fun AdminLoginScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onLoginSuccess: (UserProfile) -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {

        AppTopBar(
            title = "Login Admin",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {

            Spacer(Modifier.height(20.dp))

            AuthBrandHeader()

            Spacer(Modifier.height(40.dp))

            Text(
                text = "AREA ADMIN",
                color = Primary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Masuk sebagai Admin",
                color = Ink,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Gunakan akun petugas Sarpras untuk mengelola laporan fasilitas kampus.",
                color = Color(0xFF6B7A80),
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(28.dp))

            AppTextField(
                label = "Email Admin",
                value = email,
                onChange = {
                    email = it
                    viewModel.clearMessage()
                },
                placeholder = "admin@kampus.ac.id"
            )

            Spacer(Modifier.height(16.dp))

            AppTextField(
                label = "Password",
                value = password,
                onChange = {
                    password = it
                    viewModel.clearMessage()
                },
                placeholder = "Masukkan password",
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

            PrimaryButton(
                text = "Masuk sebagai Admin",
                onClick = {
                    viewModel.login(
                        email = email,
                        password = password,
                        expectedRole = UserProfile.ROLE_ADMIN,
                        onSuccess = onLoginSuccess
                    )
                },
                loading = state.isLoading,
                enabled = !state.isLoading
            )
        }
    }
}