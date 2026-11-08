package com.example.laporkampus.ui.home

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.laporkampus.ui.components.*
import com.example.laporkampus.ui.navigation.Routes
import com.example.laporkampus.ui.theme.*

@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel,
    userName: String = "Mahasiswa"
) {

    val state by viewModel.uiState.collectAsState()

    // Menghitung daftar laporan secara langsung dari state yang diamati Compose
    val reports = state.reports.filter { report ->
        val matchesSearch =
            report.judul.contains(state.searchQuery, ignoreCase = true) ||
            report.namaLokasi.contains(state.searchQuery, ignoreCase = true) ||
            report.kategori.contains(state.searchQuery, ignoreCase = true)

        val matchesStatus =
            state.selectedFilter == "Semua" ||
            report.status.label.equals(state.selectedFilter, ignoreCase = true)

        matchesSearch && matchesStatus
    }

    // Log Diagnostik UI
    LaunchedEffect(state.isLoading, state.reports.size, reports.size, state.selectedFilter, state.errorMessage) {
        Log.d(
            "LaporKampusUI",
            "HomeScreen: isLoading=${state.isLoading}, stateReports=${state.reports.size}, filteredReports=${reports.size}, selectedFilter='${state.selectedFilter}', errorMessage=${state.errorMessage}"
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
                selectedRoute = Routes.HOME,
                onNavigate = { route ->
                    if (route != Routes.HOME) {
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
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Routes.CREATE_REPORT)
                },
                containerColor = Primary,
                contentColor = White
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Buat laporan"
                )
            }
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
                    title = "Halo, $userName",
                    subtitle = "Laporan fasilitas kampus"
                )
            }

            // Pencarian.
            item {

                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::updateSearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = {
                        Text("Cari laporan...")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = "Cari"
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Line
                    )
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

            // Judul bagian.
            item {

                Text(
                    text = "Semua Laporan",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(
                        horizontal = 16.dp
                    )
                )
            }

            // Konten laporan.
            when {

                state.isLoading -> {

                    item {
                        LoadingView()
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
                            message = "Belum ada laporan yang ditemukan."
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
                            showAdminNote = false
                        )
                    }
                }
            }
        }
    }
}