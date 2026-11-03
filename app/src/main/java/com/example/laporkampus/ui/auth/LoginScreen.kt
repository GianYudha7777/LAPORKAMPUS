
package com.example.laporkampus.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.ui.components.AppTextField
import com.example.laporkampus.ui.components.PrimaryButton
import com.example.laporkampus.ui.theme.Ink
import com.example.laporkampus.ui.theme.Primary
import com.example.laporkampus.ui.theme.PrimaryTint
import com.example.laporkampus.ui.theme.SurfaceLight
import com.example.laporkampus.ui.theme.White

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (UserProfile) -> Unit,
    onRegisterClick: () -> Unit,
    onAdminLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {

        // Jarak atas setelah status bar.
        Spacer(Modifier.height(20.dp))

        // Header tidak memiliki aksi klik.
        AuthBrandHeader()

        Spacer(Modifier.height(38.dp))

        Text(
            text = "MAHASISWA",
            color = Primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Selamat datang!",
            color = Ink,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Masuk untuk melaporkan dan memantau fasilitas kampus.",
            color = Color(0xFF6B7A80),
            fontSize = 13.sp,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(24.dp))

        // EMAIL
        AppTextField(
            label = "Email kampus",
            value = email,
            onChange = {
                email = it
                viewModel.clearMessage()
            },
            placeholder = "nama@kampus.ac.id"
        )

        Spacer(Modifier.height(16.dp))

        // PASSWORD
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

        // LUPA PASSWORD
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {

            Text(
                text = "Lupa password?",
                color = Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(onClick = onForgotPasswordClick)
                    .padding(vertical = 12.dp)
            )
        }

        // PESAN SUKSES / ERROR
        state.successMessage?.let { message ->

            AuthMessage(
                message = message,
                isError = false
            )

            Spacer(Modifier.height(12.dp))
        }

        state.errorMessage?.let { message ->

            AuthMessage(
                message = message,
                isError = true
            )

            Spacer(Modifier.height(12.dp))
        }

        // TOMBOL LOGIN
        PrimaryButton(
            text = "Masuk",
            onClick = {
                viewModel.login(
                    email = email,
                    password = password,
                    expectedRole = UserProfile.ROLE_MAHASISWA,
                    onSuccess = onLoginSuccess
                )
            },
            loading = state.isLoading,
            enabled = !state.isLoading
        )

        Spacer(Modifier.height(18.dp))

        // PEMISAH
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFE3E7E9)
            )

            Text(
                text = "atau",
                modifier = Modifier.padding(horizontal = 12.dp),
                color = Color(0xFF8C9AA0),
                fontSize = 12.sp
            )

            HorizontalDivider(
                modifier = Modifier.weight(1f),
                color = Color(0xFFE3E7E9)
            )
        }

        Spacer(Modifier.height(18.dp))

        // LOGIN ADMIN
        OutlinedButton(
            onClick = onAdminLoginClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SurfaceLight,
                contentColor = Ink
            ),
            border = null
        ) {

            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = "Masuk sebagai Admin",
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(22.dp))

        // REGISTER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp),
            horizontalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Belum punya akun? ",
                color = Color(0xFF6B7A80),
                fontSize = 12.sp
            )

            Text(
                text = "Daftar sekarang",
                color = Primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(
                    onClick = onRegisterClick
                )
            )
        }
    }
}

@Composable
fun AuthMessage(
    message: String,
    isError: Boolean
) {

    val containerColor = if (isError) {
        Color(0xFFFCECEC)
    } else {
        PrimaryTint
    }

    val textColor = if (isError) {
        Color(0xFFD64545)
    } else {
        Primary
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = containerColor,
        shape = RoundedCornerShape(10.dp)
    ) {

        Text(
            text = message,
            color = textColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(12.dp)
        )
    }
}
