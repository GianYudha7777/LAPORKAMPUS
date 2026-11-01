package com.example.laporkampus.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.ui.components.AppBottomBar
import com.example.laporkampus.ui.components.EmptyView
import com.example.laporkampus.ui.components.ErrorView
import com.example.laporkampus.ui.components.LoadingView
import com.example.laporkampus.ui.components.OrangeHeader
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.Ink
import com.example.laporkampus.ui.theme.Primary
import com.example.laporkampus.ui.theme.PrimaryTint
import com.example.laporkampus.ui.theme.SurfaceLight
import com.example.laporkampus.ui.theme.White

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {

    val state by viewModel.uiState.collectAsState()

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val profile = state.profile

    val isAdmin = profile?.role == UserProfile.ROLE_ADMIN

    Scaffold(
        containerColor = SurfaceLight,

        bottomBar = {
            AppBottomBar(
                selectedRoute = Routes.PROFILE,
                isAdmin = isAdmin,
                onNavigate = onNavigate
            )
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            when {

                state.isLoading -> {

                    LoadingView(
                        message = "Memuat profil..."
                    )
                }

                state.errorMessage != null && profile == null -> {

                    ErrorView(
                        message = state.errorMessage
                            ?: "Terjadi kesalahan.",
                        onRetry = viewModel::loadProfile
                    )
                }

                profile == null -> {

                    EmptyView(
                        message = "Data profil belum tersedia."
                    )
                }

                else -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 12.dp)
                    ) {

                        OrangeHeader(
                            title = "Profil",
                            subtitle = "Kelola informasi akunmu"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(
                                    rememberScrollState()
                                )
                                .padding(horizontal = 16.dp)
                        ) {

                            Spacer(Modifier.height(16.dp))

                            // ==================================
                            // KARTU IDENTITAS
                            // ==================================

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = White
                                )
                            ) {

                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {

                                    val initial = profile.nama
                                        .trim()
                                        .firstOrNull()
                                        ?.uppercaseChar()
                                        ?.toString()
                                        ?: "?"

                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(PrimaryTint),
                                        contentAlignment = Alignment.Center
                                    ) {

                                        Text(
                                            text = initial,
                                            color = Primary,
                                            fontSize = 25.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(Modifier.width(14.dp))

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {

                                        Text(
                                            text = profile.nama,
                                            color = Ink,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp
                                        )

                                        Text(
                                            text = profile.email,
                                            color = Color(0xFF6B7A80),
                                            fontSize = 11.sp
                                        )

                                        Text(
                                            text = if (isAdmin) {
                                                "Petugas Administrator"
                                            } else {
                                                "NIM ${profile.nim} • Mahasiswa"
                                            },
                                            color = Primary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // ==================================
                            // STATISTIK MAHASISWA
                            // ==================================

                            if (!isAdmin) {

                                Spacer(Modifier.height(18.dp))

                                Text(
                                    text = "Statistik Laporan Saya",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Ink
                                )

                                Spacer(Modifier.height(10.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    ProfileStatCard(
                                        title = "Total",
                                        value = state.totalReports.toString(),
                                        modifier = Modifier.weight(1f)
                                    )

                                    ProfileStatCard(
                                        title = "Diproses",
                                        value = state.processingReports.toString(),
                                        modifier = Modifier.weight(1f)
                                    )

                                    ProfileStatCard(
                                        title = "Selesai",
                                        value = state.completedReports.toString(),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // ==================================
                            // PENGATURAN AKUN
                            // ==================================

                            Spacer(Modifier.height(22.dp))

                            Text(
                                text = "Pengaturan Akun",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Ink
                            )

                            Spacer(Modifier.height(10.dp))

                            // EDIT PROFILE

                            if (!isAdmin) {

                                ProfileMenuItem(
                                    icon = {
                                        Icon(
                                            Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = Primary
                                        )
                                    },
                                    title = "Edit Profil",
                                    subtitle = "Ubah nama dan NIM",
                                    onClick = {
                                        onNavigate(Routes.EDIT_PROFILE)
                                    }
                                )

                                Spacer(Modifier.height(8.dp))
                            }

                            // NOTIFIKASI

                            ProfileMenuItem(
                                icon = {
                                    Icon(
                                        Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = Primary
                                    )
                                },
                                title = "Notifikasi",
                                subtitle = "Atur pemberitahuan status laporan",
                                trailing = {

                                    Switch(
                                        checked = state.notificationsEnabled,
                                        onCheckedChange = { enabled ->
                                            viewModel.updateNotificationPreference(
                                                enabled
                                            )
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = White,
                                            checkedTrackColor = Primary
                                        )
                                    )
                                },
                                onClick = {
                                    viewModel.updateNotificationPreference(
                                        !state.notificationsEnabled
                                    )
                                }
                            )

                            Spacer(Modifier.height(8.dp))

                            // BANTUAN

                            ProfileMenuItem(
                                icon = {
                                    Icon(
                                        Icons.Outlined.HelpOutline,
                                        contentDescription = null,
                                        tint = Primary
                                    )
                                },
                                title = "Bantuan",
                                subtitle = "Panduan penggunaan LaporKampus",
                                onClick = {
                                    onNavigate(Routes.HELP)
                                }
                            )

                            Spacer(Modifier.height(8.dp))

                            // KELUAR

                            ProfileMenuItem(
                                icon = {
                                    Icon(
                                        Icons.Outlined.Logout,
                                        contentDescription = null,
                                        tint = Color(0xFFD64545)
                                    )
                                },
                                title = "Keluar",
                                subtitle = "Akhiri sesi akun",
                                titleColor = Color(0xFFD64545),
                                onClick = {
                                    showLogoutDialog = true
                                }
                            )

                            Spacer(Modifier.height(24.dp))

                            Text(
                                text = "LaporKampus • Versi 1.0",
                                color = Color(0xFF9AA6AB),
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(bottom = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // ==================================
    // DIALOG LOGOUT
    // ==================================

    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },

            title = {
                Text("Keluar dari akun?")
            },

            text = {
                Text(
                    "Apakah kamu yakin ingin mengakhiri sesi LaporKampus?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showLogoutDialog = false

                        // Mengakhiri sesi Firebase.
                        viewModel.logout()

                        // Kembali ke halaman login.
                        onLogout()
                    }
                ) {

                    Text(
                        text = "Keluar",
                        color = Color(0xFFD64545)
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

// ==================================
// KARTU STATISTIK
// ==================================

@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 16.dp,
                    horizontal = 6.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = value,
                color = Primary,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = title,
                color = Color(0xFF6B7A80),
                fontSize = 10.sp
            )
        }
    }
}

// ==================================
// ITEM MENU PROFILE
// ==================================

@Composable
private fun ProfileMenuItem(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    titleColor: Color = Ink,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = White
        ),
        onClick = onClick
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = titleColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = subtitle,
                    color = Color(0xFF8A979C),
                    fontSize = 10.sp
                )
            }

            trailing?.invoke()
        }
    }
}