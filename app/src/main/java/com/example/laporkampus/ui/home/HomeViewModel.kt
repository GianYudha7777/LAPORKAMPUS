package com.example.laporkampus.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val reports: List<Report> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "Semua",
    val errorMessage: String? = null
)

class HomeViewModel(
    private val repository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    private var reportJob: Job? = null

    init {
        loadReports()
    }

    // Mengambil semua laporan secara realtime dari repository.
    fun loadReports() {
        reportJob?.cancel()

        reportJob = viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.observeAllReports()
                .catch { exception ->
                    Log.d("LaporKampusDiag", "HomeViewModel: Error observeAllReports = ${exception.message}", exception)

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Gagal memuat laporan."
                    )
                }
                .collect { snapshot ->
                    val reports = snapshot.reports
                    val isFromCache = snapshot.isFromCache

                    if (isFromCache && reports.isEmpty()) {
                        Log.d("LaporKampusDiag", "HomeViewModel: Cache snapshot count=0, isFromCache=true (Menunggu respon server...)")
                        _uiState.value = _uiState.value.copy(
                            isLoading = _uiState.value.reports.isEmpty()
                        )
                    } else {
                        if (!isFromCache) {
                            Log.d("LaporKampusDiag", "HomeViewModel: Server snapshot count=${reports.size}, isFromCache=false")
                        } else {
                            Log.d("LaporKampusDiag", "HomeViewModel: Cache snapshot count=${reports.size}, isFromCache=true")
                        }

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            reports = reports,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun updateSearch(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query
        )
    }

    fun updateFilter(filter: String) {
        _uiState.value = _uiState.value.copy(
            selectedFilter = filter
        )
    }

    // Pencarian dan filter dilakukan pada data yang diterima.
    fun filteredReports(): List<Report> {

        val state = _uiState.value

        return state.reports.filter { report ->

            val matchesSearch =
                report.judul.contains(
                    state.searchQuery,
                    ignoreCase = true
                ) ||
                        report.namaLokasi.contains(
                            state.searchQuery,
                            ignoreCase = true
                        ) ||
                        report.kategori.contains(
                            state.searchQuery,
                            ignoreCase = true
                        )

            val matchesStatus =
                state.selectedFilter == "Semua" ||
                        report.status.label == state.selectedFilter

            matchesSearch && matchesStatus
        }
    }

    class Factory(
        private val repository: ReportRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(repository) as T
            }

            throw IllegalArgumentException(
                "ViewModel tidak dikenal: ${modelClass.name}"
            )
        }
    }
}