package com.example.laporkampus.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.Primary
import com.example.laporkampus.ui.theme.White
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@Composable
fun SplashScreen(
    onFinished: (String) -> Unit
) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {

        delay(1500)

        val destination = withContext(Dispatchers.IO) {
            resolveStartDestination(context)
        }

        onFinished(destination)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary),
        contentAlignment = Alignment.Center
    ) {

        // Dekorasi lingkaran.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 70.dp, y = (-60).dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(
                    White.copy(alpha = 0.12f)
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-90).dp, y = 80.dp)
                .size(230.dp)
                .clip(CircleShape)
                .background(
                    White.copy(alpha = 0.12f)
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(White),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Logo LaporKampus",
                    tint = Primary,
                    modifier = Modifier.size(58.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "LaporKampus",
                color = White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Laporkan. Pantau. Selesai.",
                color = White.copy(alpha = 0.92f),
                fontSize = 14.sp
            )
        }

        Text(
            text = "Versi 1.0",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp),
            color = White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

// Memeriksa sesi dan role pengguna.
private suspend fun resolveStartDestination(
    context: android.content.Context
): String {

    return try {

        val firebaseApp = FirebaseApp
            .getApps(context)
            .firstOrNull()
            ?: return Routes.LOGIN

        val firebaseAuth = FirebaseAuth.getInstance(firebaseApp)

        val currentUser = firebaseAuth.currentUser
            ?: return Routes.LOGIN

        val userDocument = FirebaseFirestore
            .getInstance(firebaseApp)
            .collection("users")
            .document(currentUser.uid)
            .get()
            .await()

        when (userDocument.getString("role")) {

            "mahasiswa" -> Routes.HOME

            "admin" -> Routes.ADMIN_DASHBOARD

            else -> Routes.LOGIN
        }

    } catch (_: Exception) {

        Routes.LOGIN
    }
}