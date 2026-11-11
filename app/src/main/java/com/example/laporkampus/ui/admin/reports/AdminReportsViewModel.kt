package com.example.laporkampus.ui.admin.reports

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class AdminReportsUiState(
    val isLoading: Boolean = true,
    val reports: List<Report> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = "Semua",
    val errorMessage: String? = null
)

class AdminReportsViewModel(
    private val repository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReportsUiState())
    val uiState: StateFlow<AdminReportsUiState> = _uiState.asStateFlow()

    private var reportJob: Job? = null

    init {
        loadReports()
    }

    fun loadReports() {
        reportJob?.cancel()

        reportJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.observeAllReports()
                .catch { exception ->
                    Log.d("LaporKampusDiag", "AdminReportsViewModel: observeAllReports error = ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Gagal memuat daftar laporan."
                    )
                }
                .collect { snapshot ->
                    val reports = snapshot.reports
                    val isFromCache = snapshot.isFromCache

                    if (isFromCache && reports.isEmpty()) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = _uiState.value.reports.isEmpty()
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            reports = reports,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun updateFilter(filter: String) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    class Factory(
        private val repository: ReportRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AdminReportsViewModel::class.java)) {
                return AdminReportsViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
