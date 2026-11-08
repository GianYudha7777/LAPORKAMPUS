package com.example.laporkampus.ui.detail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.data.repository.FirestoreReportRepository
import com.example.laporkampus.data.repository.ReportRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class ReportDetailUiState(
    val isReportLoading: Boolean = true,
    val report: Report? = null,
    val isReportNotFound: Boolean = false,
    val reportError: String? = null,

    val isHistoryLoading: Boolean = true,
    val historyList: List<ReportStatusHistory> = emptyList(),
    val isHistoryAccessDenied: Boolean = false,
    val historyError: String? = null
)

class ReportDetailViewModel(
    private val reportRepository: ReportRepository = FirestoreReportRepository(),
    private val reportId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportDetailUiState())
    val uiState: StateFlow<ReportDetailUiState> = _uiState.asStateFlow()

    private var reportJob: Job? = null
    private var historyJob: Job? = null

    init {
        Log.d("LaporKampusDiag", "ReportDetailViewModel init with reportId = '$reportId'")
        loadReportDetail()
        loadReportHistory()
    }

    fun loadReportDetail() {
        reportJob?.cancel()

        if (reportId.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isReportLoading = false,
                isReportNotFound = true,
                reportError = "ID Laporan tidak valid."
            )
            return
        }

        reportJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isReportLoading = true,
                reportError = null
            )

            reportRepository.observeReportById(reportId)
                .catch { exception ->
                    Log.d("LaporKampusDiag", "ReportDetailViewModel: Error observeReportById = ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(
                        isReportLoading = false,
                        reportError = exception.localizedMessage ?: "Gagal memuat detail laporan."
                    )
                }
                .collect { report ->
                    Log.d("LaporKampusDiag", "ReportDetailViewModel: observeReportById received report = ${report?.judul}")
                    if (report != null) {
                        _uiState.value = _uiState.value.copy(
                            isReportLoading = false,
                            report = report,
                            isReportNotFound = false,
                            reportError = null
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isReportLoading = false,
                            report = null,
                            isReportNotFound = true,
                            reportError = null
                        )
                    }
                }
        }
    }

    fun loadReportHistory() {
        historyJob?.cancel()

        if (reportId.isBlank()) {
            _uiState.value = _uiState.value.copy(
                isHistoryLoading = false,
                historyList = emptyList()
            )
            return
        }

        historyJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isHistoryLoading = true,
                historyError = null,
                isHistoryAccessDenied = false
            )

            reportRepository.observeReportHistory(reportId)
                .catch { exception ->
                    Log.d("LaporKampusDiag", "ReportDetailViewModel: Error observeReportHistory = ${exception.message}", exception)
                    val isPermissionDenied = exception is FirebaseFirestoreException &&
                            exception.code == FirebaseFirestoreException.Code.PERMISSION_DENIED

                    if (isPermissionDenied || exception.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true) {
                        _uiState.value = _uiState.value.copy(
                            isHistoryLoading = false,
                            isHistoryAccessDenied = true,
                            historyError = null
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isHistoryLoading = false,
                            isHistoryAccessDenied = false,
                            historyError = exception.localizedMessage ?: "Gagal memuat riwayat status."
                        )
                    }
                }
                .collect { history ->
                    Log.d("LaporKampusDiag", "ReportDetailViewModel: observeReportHistory received count = ${history.size}")
                    _uiState.value = _uiState.value.copy(
                        isHistoryLoading = false,
                        historyList = history,
                        isHistoryAccessDenied = false,
                        historyError = null
                    )
                }
        }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val reportId: String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ReportDetailViewModel::class.java)) {
                return ReportDetailViewModel(reportRepository, reportId) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
