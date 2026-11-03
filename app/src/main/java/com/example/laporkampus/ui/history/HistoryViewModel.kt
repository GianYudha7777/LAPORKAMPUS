package com.example.laporkampus.ui.history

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
        loadReports()
    }

    // Hanya mengambil laporan yang dibuat oleh pengguna aktif.
    fun loadReports() {

        reportJob?.cancel()

        reportJob = viewModelScope.launch {

            if (userId.isBlank()) {

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Sesi pengguna tidak ditemukan."
                )

                return@launch
            }

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.observeMyReports(userId)
                .catch { exception ->

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Gagal memuat riwayat."
                    )
                }
                .collect { reports ->

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        reports = reports,
                        errorMessage = null
                    )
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
                    report.status.label == state.selectedFilter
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