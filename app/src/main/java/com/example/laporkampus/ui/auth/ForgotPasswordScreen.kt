package com.example.laporkampus.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.components.AppTopBar
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.Primary
import com.example.laporkampus.ui.theme.White

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit
) {

    var email by remember { mutableStateOf("") }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .imePadding()
    ) {

        AppTopBar(
            title = "Lupa Password",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.height(32.dp))

            Icon(
                imageVector = Icons.Outlined.MarkEmailRead,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(72.dp)
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Reset Password",
                fontSize = 23.sp,
                color = Color(0xFF1F2A2E)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Masukkan email yang terdaftar. Kami akan mengirimkan tautan untuk mengatur ulang password.",
                color = Color(0xFF6B7A80),
                fontSize = 13.sp,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(28.dp))

            AppTextField(
                label = "Email Kampus",
                value = email,
                onChange = {
                    email = it
                    viewModel.clearMessage()
                },
                placeholder = "nama@kampus.ac.id"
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
                text = "Kirim Link Reset",
                onClick = {
                    viewModel.resetPassword(email)
                },
                loading = state.isLoading,
                enabled = !state.isLoading
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}