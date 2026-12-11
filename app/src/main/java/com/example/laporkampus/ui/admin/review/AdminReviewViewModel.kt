package com.example.laporkampus.ui.admin.review

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.data.repository.AuthRepository
import com.example.laporkampus.data.repository.ReportRepository
import com.example.laporkampus.data.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class AdminReviewUiState(
    val isReportLoading: Boolean = true,
    val report: Report? = null,
    val isReportNotFound: Boolean = false,
    val reportError: String? = null,

    val isHistoryLoading: Boolean = true,
    val historyList: List<ReportStatusHistory> = emptyList(),
    val isHistoryAccessDenied: Boolean = false,
    val historyError: String? = null,

    val selectedStatus: ReportStatus? = null,
    val adminNote: String = "",
    val noteError: String? = null,

    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class AdminReviewViewModel(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val reportId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReviewUiState())
    val uiState: StateFlow<AdminReviewUiState> = _uiState.asStateFlow()

    private var reportJob: Job? = null
    private var historyJob: Job? = null

    init {
        Log.d("LaporKampusDiag", "AdminReviewViewModel init with reportId = '$reportId'")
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
                    Log.d("LaporKampusDiag", "AdminReviewViewModel: observeReportById error = ${exception.message}", exception)
                    _uiState.value = _uiState.value.copy(
                        isReportLoading = false,
                        reportError = exception.localizedMessage ?: "Gagal memuat detail laporan."
                    )
                }
                .collect { report ->
                    if (report != null) {
                        val allowed = getAllowedTransitions(report.status)
                        val currentSelected = _uiState.value.selectedStatus
                        val newSelected = if (currentSelected != null && currentSelected in allowed) {
                            currentSelected
                        } else {
                            allowed.firstOrNull()
                        }

                        _uiState.value = _uiState.value.copy(
                            isReportLoading = false,
                            report = report,
                            selectedStatus = newSelected,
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
                    Log.d("LaporKampusDiag", "AdminReviewViewModel: observeReportHistory error = ${exception.message}", exception)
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
                    _uiState.value = _uiState.value.copy(
                        isHistoryLoading = false,
                        historyList = history,
                        isHistoryAccessDenied = false,
                        historyError = null
                    )
                }
        }
    }

    fun selectStatus(status: ReportStatus) {
        _uiState.value = _uiState.value.copy(
            selectedStatus = status,
            noteError = null,
            actionErrorMessage = null
        )
    }

    fun updateAdminNote(note: String) {
        _uiState.value = _uiState.value.copy(
            adminNote = note,
            noteError = if (note.isNotBlank() && _uiState.value.noteError != null) null else _uiState.value.noteError
        )
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(actionSuccessMessage = null)
    }

    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(actionErrorMessage = null)
    }

    fun submitStatusUpdate() {
        if (_uiState.value.isSubmitting) return

        if (reportId.isBlank()) {
            _uiState.value = _uiState.value.copy(actionErrorMessage = "ID Laporan tidak valid.")
            return
        }

        val targetStatus = _uiState.value.selectedStatus
        if (targetStatus == null) {
            _uiState.value = _uiState.value.copy(actionErrorMessage = "Pilih status baru terlebih dahulu.")
            return
        }

        val noteText = _uiState.value.adminNote.trim()
        if (targetStatus == ReportStatus.DITOLAK && noteText.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                noteError = "Catatan wajib diisi saat menolak laporan.",
                actionErrorMessage = "Harap berikan alasan penolakan pada catatan admin."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                actionErrorMessage = null,
                actionSuccessMessage = null,
                noteError = null
            )

            try {
                // 1. Ambil UID menggunakan AuthRepository.currentUserId()
                val uid = authRepository.currentUserId()
                if (uid.isNullOrBlank()) {
                    throw IllegalStateException("Sesi admin berakhir. Silakan login kembali.")
                }

                // 2. Ambil profil admin melalui UserRepository.getProfile(uid)
                val profile = userRepository.getProfile(uid)

                // 3. Pastikan role == UserProfile.ROLE_ADMIN
                if (profile.role != UserProfile.ROLE_ADMIN) {
                    throw IllegalStateException("Akses ditolak. Pengguna bukan Administrator.")
                }

                // 4. Ambil nama resmi admin dari profil Firestore
                val adminNama = profile.nama.ifBlank { "Petugas Sarpras" }

                // 5 & 6. Panggil reportRepository.updateReportStatus
                val result = reportRepository.updateReportStatus(
                    reportId = reportId,
                    statusBaru = targetStatus,
                    catatan = noteText.ifEmpty { null },
                    adminId = uid,
                    adminNama = adminNama
                )

                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isSubmitting = false,
                            adminNote = "",
                            actionSuccessMessage = "Status laporan berhasil diperbarui menjadi ${targetStatus.label}."
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value = _uiState.value.copy(
                            isSubmitting = false,
                            actionErrorMessage = formatErrorMessage(exception)
                        )
                    }
                )
            } catch (exception: Exception) {
                if (exception is CancellationException) throw exception
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    actionErrorMessage = formatErrorMessage(exception)
                )
            }
        }
    }

    private fun formatErrorMessage(exception: Throwable): String {
        val message = exception.localizedMessage ?: exception.message ?: ""
        return when {
            message.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "Izin ditolak. Anda tidak memiliki wewenang untuk mengubah laporan ini."
            message.contains("tidak ditemukan", ignoreCase = true) ->
                "Laporan tidak ditemukan di database."
            message.contains("tidak diizinkan", ignoreCase = true) || message.contains("tidak sah", ignoreCase = true) ->
                message
            message.contains("sama dengan status saat ini", ignoreCase = true) ->
                "Status baru sama dengan status saat ini. Laporan mungkin baru saja diubah oleh admin lain."
            message.contains("network", ignoreCase = true) || message.contains("UNAVAILABLE", ignoreCase = true) ->
                "Koneksi internet bermasalah. Periksa jaringan Anda dan coba lagi."
            else -> message.ifBlank { "Terjadi kesalahan saat memperbarui status laporan." }
        }
    }

    companion object {
        fun getAllowedTransitions(currentStatus: ReportStatus): List<ReportStatus> {
            return when (currentStatus) {
                ReportStatus.MENUNGGU -> listOf(ReportStatus.DIPROSES, ReportStatus.DITOLAK)
                ReportStatus.DIPROSES -> listOf(ReportStatus.SELESAI, ReportStatus.DITOLAK)
                ReportStatus.SELESAI -> emptyList()
                ReportStatus.DITOLAK -> emptyList()
            }
        }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val authRepository: AuthRepository,
        private val userRepository: UserRepository,
        private val reportId: String
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AdminReviewViewModel::class.java)) {
                return AdminReviewViewModel(
                    reportRepository = reportRepository,
                    authRepository = authRepository,
                    userRepository = userRepository,
                    reportId = reportId
                ) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
