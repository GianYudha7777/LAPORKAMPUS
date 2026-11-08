package com.example.laporkampus.ui.history

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.laporkampus.ui.components.*
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.SurfaceLight

@Composable
fun HistoryScreen(
    navController: NavController,
    viewModel: HistoryViewModel
) {

    val state by viewModel.uiState.collectAsState()

    // Menghitung daftar laporan secara langsung dari state yang diamati Compose
    val reports = state.reports.filter { report ->
        state.selectedFilter == "Semua" ||
        report.status.label.equals(state.selectedFilter, ignoreCase = true)
    }

    // Log Diagnostik UI
    LaunchedEffect(state.isLoading, state.reports.size, reports.size, state.selectedFilter, state.errorMessage) {
        Log.d(
            "LaporKampusUI",
            "HistoryScreen: isLoading=${state.isLoading}, stateReports=${state.reports.size}, filteredReports=${reports.size}, selectedFilter='${state.selectedFilter}', errorMessage=${state.errorMessage}"
        )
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
                selectedRoute = Routes.HISTORY,
                onNavigate = { route ->
                    if (route != Routes.HISTORY) {
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Header.
            item {

                OrangeHeader(
                    title = "Riwayat Laporan",
                    subtitle = "Laporan yang pernah kamu kirim"
                )
            }

            // Filter status.
            item {

                FilterChips(
                    options = filters,
                    selected = state.selectedFilter,
                    onSelect = viewModel::updateFilter
                )
            }

            // Daftar riwayat.
            when {

                state.isLoading -> {

                    item {
                        LoadingView(
                            message = "Memuat riwayat laporan..."
                        )
                    }
                }

                state.errorMessage != null -> {

                    item {
                        ErrorView(
                            message = state.errorMessage!!,
                            onRetry = viewModel::loadReports
                        )
                    }
                }

                reports.isEmpty() -> {

                    item {
                        EmptyView(
                            message = "Kamu belum pernah membuat laporan."
                        )
                    }
                }

                else -> {

                    items(
                        items = reports,
                        key = { it.id }
                    ) { report ->

                        ReportCard(
                            report = report,
                            onClick = {
                                navController.navigate(
                                    Routes.detail(report.id)
                                )
                            },
                            showAdminNote = true
                        )
                    }
                }
            }
        }
    }
}