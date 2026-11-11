package com.example.laporkampus.ui.admin.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.ui.components.AppBottomBar
import com.example.laporkampus.ui.components.EmptyView
import com.example.laporkampus.ui.components.ErrorView
import com.example.laporkampus.ui.components.LoadingView
import com.example.laporkampus.ui.components.OrangeHeader
import com.example.laporkampus.ui.components.OutlinedActionButton
import com.example.laporkampus.ui.components.ReportCard
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.*

@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel,
    onNavigate: (String) -> Unit,
    onViewAllReports: () -> Unit,
    onReportClick: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = SurfaceLight,
        bottomBar = {
            AppBottomBar(
                selectedRoute = Routes.ADMIN_DASHBOARD,
                onNavigate = onNavigate,
                isAdmin = true
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                OrangeHeader(
                    title = "Dashboard Admin",
                    subtitle = "Ringkasan penanganan fasilitas kampus"
                )
            }

            when {
                state.isLoading && state.reports.isEmpty() -> {
                    item {
                        LoadingView(message = "Memuat data dashboard...")
                    }
                }

                state.errorMessage != null && state.reports.isEmpty() -> {
                    item {
                        ErrorView(
                            message = state.errorMessage ?: "Gagal memuat data dashboard.",
                            onRetry = viewModel::loadDashboardData
                        )
                    }
                }

                else -> {
                    // Kartu Total Laporan
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            border = BorderStroke(1.dp, Line)
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Assignment,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Total Laporan Masuk",
                                        fontSize = 13.sp,
                                        color = Gray
                                    )
                                    Text(
                                        text = "${state.totalCount}",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Ink
                                    )
                                }
                            }
                        }
                    }

                    // Grid Kartu Status (2 Baris x 2 Kolom)
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatusStatCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Menunggu",
                                    count = state.menungguCount,
                                    icon = Icons.Outlined.HourglassTop,
                                    accentColor = StatusWaiting,
                                    backgroundColor = PrimaryTint
                                )
                                StatusStatCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Diproses",
                                    count = state.diprosesCount,
                                    icon = Icons.Outlined.Build,
                                    accentColor = StatusProcessing,
                                    backgroundColor = SoftBlue
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatusStatCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Selesai",
                                    count = state.selesaiCount,
                                    icon = Icons.Outlined.CheckCircle,
                                    accentColor = StatusDone,
                                    backgroundColor = SoftTeal
                                )
                                StatusStatCard(
                                    modifier = Modifier.weight(1f),
                                    title = "Ditolak",
                                    count = state.ditolakCount,
                                    icon = Icons.Outlined.Cancel,
                                    accentColor = StatusRejected,
                                    backgroundColor = SoftRed
                                )
                            }
                        }
                    }

                    // Judul Bagian Laporan Terbaru
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Laporan Terbaru",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Ink
                            )

                            TextButton(onClick = onViewAllReports) {
                                Text(
                                    text = "Lihat Semua",
                                    color = Primary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    // Daftar Laporan Terbaru
                    if (state.recentReports.isEmpty()) {
                        item {
                            EmptyView(message = "Belum ada laporan masuk.")
                        }
                    } else {
                        items(
                            items = state.recentReports,
                            key = { it.id }
                        ) { report ->
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                ReportCard(
                                    report = report,
                                    onClick = { onReportClick(report.id) },
                                    showAdminNote = true
                                )
                            }
                        }

                        item {
                            OutlinedActionButton(
                                text = "Buka Seluruh Laporan",
                                onClick = onViewAllReports,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusStatCard(
    modifier: Modifier = Modifier,
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    backgroundColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(backgroundColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "$count",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
            }

            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Gray
            )
        }
    }
}
