package com.example.laporkampus.ui.admin.reports

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.ui.components.AppBottomBar
import com.example.laporkampus.ui.components.EmptyView
import com.example.laporkampus.ui.components.ErrorView
import com.example.laporkampus.ui.components.FilterChips
import com.example.laporkampus.ui.components.LoadingView
import com.example.laporkampus.ui.components.OrangeHeader
import com.example.laporkampus.ui.components.ReportCard
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.*

@Composable
fun AdminReportsScreen(
    viewModel: AdminReportsViewModel,
    onNavigate: (String) -> Unit,
    onReportClick: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val filteredReports = remember(state.reports, state.searchQuery, state.selectedFilter) {
        state.reports.filter { report ->
            val matchesSearch = state.searchQuery.isBlank() ||
                    report.judul.contains(state.searchQuery, ignoreCase = true) ||
                    report.namaLokasi.contains(state.searchQuery, ignoreCase = true) ||
                    report.kategori.contains(state.searchQuery, ignoreCase = true)

            val matchesFilter = when (state.selectedFilter) {
                "Semua" -> true
                "Menunggu" -> report.status == ReportStatus.MENUNGGU
                "Diproses" -> report.status == ReportStatus.DIPROSES
                "Selesai" -> report.status == ReportStatus.SELESAI
                "Ditolak" -> report.status == ReportStatus.DITOLAK
                else -> report.status.label.equals(state.selectedFilter, ignoreCase = true)
            }

            matchesSearch && matchesFilter
        }
    }

    val filters = listOf(
        "Semua",
        "Menunggu",
        "Diproses",
        "Selesai",
        "Ditolak"
    )

    Scaffold(
        containerColor = SurfaceLight,
        bottomBar = {
            AppBottomBar(
                selectedRoute = Routes.ADMIN_REPORTS,
                onNavigate = onNavigate,
                isAdmin = true
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                OrangeHeader(
                    title = "Semua Laporan",
                    subtitle = "Daftar seluruh laporan fasilitas kampus"
                )
            }

            // Pencarian
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = {
                        Text("Cari judul laporan...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Cari"
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Hapus pencarian"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Line,
                        focusedContainerColor = White,
                        unfocusedContainerColor = White
                    )
                )
            }

            // Filter status
            item {
                FilterChips(
                    options = filters,
                    selected = state.selectedFilter,
                    onSelect = viewModel::updateFilter
                )
            }

            // Jumlah Laporan Sesuai Filter
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Menampilkan ${filteredReports.size} laporan",
                        fontSize = 12.sp,
                        color = Gray,
                        fontWeight = FontWeight.Medium
                    )

                    if (state.selectedFilter != "Semua" || state.searchQuery.isNotBlank()) {
                        Text(
                            text = "Total: ${state.reports.size}",
                            fontSize = 12.sp,
                            color = Placeholder
                        )
                    }
                }
            }

            // Konten Laporan
            when {
                state.isLoading && state.reports.isEmpty() -> {
                    item {
                        LoadingView(message = "Memuat daftar seluruh laporan...")
                    }
                }

                state.errorMessage != null && state.reports.isEmpty() -> {
                    item {
                        ErrorView(
                            message = state.errorMessage ?: "Gagal memuat laporan.",
                            onRetry = viewModel::loadReports
                        )
                    }
                }

                filteredReports.isEmpty() -> {
                    item {
                        EmptyView(
                            message = if (state.searchQuery.isNotBlank() || state.selectedFilter != "Semua") {
                                "Tidak ada laporan yang sesuai kriteria pencarian atau filter."
                            } else {
                                "Belum ada laporan masuk."
                            }
                        )
                    }
                }

                else -> {
                    items(
                        items = filteredReports,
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
                }
            }
        }
    }
}
