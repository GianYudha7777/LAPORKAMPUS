package com.example.laporkampus.ui.admin.dashboard

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.repository.ReportRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class AdminDashboardUiState(
    val isLoading: Boolean = true,
    val reports: List<Report> = emptyList(),
    val totalCount: Int = 0,
    val menungguCount: Int = 0,
    val diprosesCount: Int = 0,
    val selesaiCount: Int = 0,
    val ditolakCount: Int = 0,
    val recentReports: List<Report> = emptyList(),
    val errorMessage: String? = null
)

class AdminDashboardViewModel(
    private val repository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    private var reportJob: Job? = null

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        reportJob?.cancel()

        reportJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            repository.observeAllReports()
                .catch { exception ->
                    Log.d("LaporKampusDiag", "AdminDashboardViewModel: observeAllReports error = ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Gagal memuat data dashboard."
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
                        val total = reports.size
                        val menunggu = reports.count { it.status == ReportStatus.MENUNGGU }
                        val diproses = reports.count { it.status == ReportStatus.DIPROSES }
                        val selesai = reports.count { it.status == ReportStatus.SELESAI }
                        val ditolak = reports.count { it.status == ReportStatus.DITOLAK }
                        val recent = reports.take(5)

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            reports = reports,
                            totalCount = total,
                            menungguCount = menunggu,
                            diprosesCount = diproses,
                            selesaiCount = selesai,
                            ditolakCount = ditolak,
                            recentReports = recent,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    class Factory(
        private val repository: ReportRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AdminDashboardViewModel::class.java)) {
                return AdminDashboardViewModel(repository) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
