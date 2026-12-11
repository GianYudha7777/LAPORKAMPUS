package com.example.laporkampus.ui.history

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

data class HistoryUiState(
    val isLoading: Boolean = true,
    val reports: List<Report> = emptyList(),
    val selectedFilter: String = "Semua",
    val errorMessage: String? = null
)

class HistoryViewModel(
    private val repository: ReportRepository,
    private val userId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState = _uiState.asStateFlow()

    private var reportJob: Job? = null

    init {
        Log.d("LaporKampusHistory", "HistoryViewModel init: userId = '$userId'")
        loadReports()
    }

    // Hanya mengambil laporan yang dibuat oleh pengguna aktif.
    fun loadReports() {

        reportJob?.cancel()

        reportJob = viewModelScope.launch {

            Log.d("LaporKampusDiag", "HistoryViewModel: UID yang digunakan History = '$userId'")

            if (userId.isBlank()) {
                Log.d("LaporKampusDiag", "HistoryViewModel: userId kosong! Sesi pengguna tidak ditemukan.")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
                )

                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.observeMyReports(userId)
                .catch { exception ->
                    Log.d("LaporKampusDiag", "HistoryViewModel: Error saat observeMyReports = ${exception.message}", exception)

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Gagal memuat riwayat."
                    )
                }
                .collect { snapshot ->
                    val reports = snapshot.reports
                    val isFromCache = snapshot.isFromCache

                    if (isFromCache && reports.isEmpty()) {
                        Log.d("LaporKampusDiag", "HistoryViewModel (UID '$userId'): Cache snapshot count=0, isFromCache=true (Menunggu respon server...)")
                        _uiState.value = _uiState.value.copy(
                            isLoading = _uiState.value.reports.isEmpty()
                        )
                    } else {
                        if (!isFromCache) {
                            Log.d("LaporKampusDiag", "HistoryViewModel (UID '$userId'): Server snapshot count=${reports.size}, isFromCache=false")
                        } else {
                            Log.d("LaporKampusDiag", "HistoryViewModel (UID '$userId'): Cache snapshot count=${reports.size}, isFromCache=true")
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

    fun updateFilter(filter: String) {

        _uiState.value = _uiState.value.copy(
            selectedFilter = filter
        )
    }

    fun filteredReports(): List<Report> {

        val state = _uiState.value

        return state.reports.filter { report ->

            state.selectedFilter == "Semua" ||
                    report.status.label.equals(state.selectedFilter, ignoreCase = true)
        }
    }

    class Factory(
        private val repository: ReportRepository,
        private val userId: String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                return HistoryViewModel(
                    repository,
                    userId
                ) as T
            }

            throw IllegalArgumentException(
                "ViewModel tidak dikenal: ${modelClass.name}"
            )
        }
    }
}