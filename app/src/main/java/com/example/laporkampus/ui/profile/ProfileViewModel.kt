package com.example.laporkampus.ui.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.data.repository.AuthRepository
import com.example.laporkampus.data.repository.ReportRepository
import com.example.laporkampus.data.repository.UserRepository
import com.example.laporkampus.util.NotificationPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class ProfileUiState(

    val isLoading: Boolean = true,

    val isSaving: Boolean = false,

    val profile: UserProfile? = null,

    val reports: List<Report> = emptyList(),

    val totalReports: Int = 0,

    val processingReports: Int = 0,

    val completedReports: Int = 0,

    val notificationsEnabled: Boolean = true,

    val errorMessage: String? = null,

    val successMessage: String? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val notificationPreferences: NotificationPreferences,
    private val userId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            notificationsEnabled =
                notificationPreferences.isEnabled()
        )
    )

    val uiState = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    // ==================================
    // MEMUAT PROFIL
    // ==================================

    fun loadProfile() {

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {

                if (userId.isBlank()) {
                    throw Exception(
                        "Sesi pengguna tidak ditemukan."
                    )
                }

                val profile = userRepository.getProfile(
                    userId
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    profile = profile,
                    errorMessage = null
                )

                // Statistik hanya untuk mahasiswa.
                if (
                    profile.role == UserProfile.ROLE_MAHASISWA
                ) {
                    observeMyReports()
                }

            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.localizedMessage
                        ?: "Gagal memuat profil."
                )
            }
        }
    }

    // ==================================
    // STATISTIK LAPORAN MAHASISWA
    // ==================================

    private fun observeMyReports() {

        viewModelScope.launch {

            reportRepository
                .observeMyReports(userId)
                .catch { exception ->
                    Log.d("LaporKampusDiag", "ProfileViewModel: Error observeMyReports = ${exception.message}", exception)

                    _uiState.value = _uiState.value.copy(
                        errorMessage = exception.localizedMessage
                            ?: "Gagal mengambil statistik laporan."
                    )
                }
                .collect { snapshot ->
                    val reports = snapshot.reports
                    val isFromCache = snapshot.isFromCache

                    Log.d("LaporKampusDiag", "ProfileViewModel (UID '$userId'): observeMyReports count=${reports.size}, isFromCache=$isFromCache")

                    if (isFromCache && reports.isEmpty() && _uiState.value.reports.isEmpty()) {
                        Log.d("LaporKampusDiag", "ProfileViewModel: Cache statistik kosong. Menunggu data server...")
                        return@collect
                    }

                    _uiState.value = _uiState.value.copy(
                        reports = reports,
                        totalReports = reports.size,
                        processingReports = reports.count {
                            it.status == ReportStatus.DIPROSES
                        },
                        completedReports = reports.count {
                            it.status == ReportStatus.SELESAI
                        }
                    )
                }
        }
    }

    // ==================================
    // EDIT PROFIL
    // ==================================

    fun updateProfile(
        nama: String,
        nim: String,
        onSuccess: () -> Unit
    ) {

        val cleanNama = nama.trim()
        val cleanNim = nim.trim()

        if (cleanNama.isBlank()) {
            setError("Nama lengkap tidak boleh kosong.")
            return
        }

        if (
            cleanNim.isBlank() ||
            !cleanNim.all { it.isDigit() }
        ) {
            setError("NIM wajib diisi dengan angka.")
            return
        }

        viewModelScope.launch {

            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                successMessage = null
            )

            try {

                userRepository.updateProfile(
                    uid = userId,
                    nama = cleanNama,
                    nim = cleanNim
                )

                val updatedProfile =
                    userRepository.getProfile(userId)

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    profile = updatedProfile,
                    successMessage = "Profil berhasil diperbarui."
                )

                onSuccess()

            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = exception.localizedMessage
                        ?: "Gagal memperbarui profil."
                )
            }
        }
    }

    // ==================================
    // PREFERENSI NOTIFIKASI
    // ==================================

    fun updateNotificationPreference(
        enabled: Boolean
    ) {

        notificationPreferences.setEnabled(enabled)

        _uiState.value = _uiState.value.copy(
            notificationsEnabled = enabled
        )
    }

    // ==================================
    // LOGOUT
    // ==================================

    fun logout() {
        authRepository.logout()
    }

    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            errorMessage = message,
            successMessage = null
        )
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }

    // ==================================
    // FACTORY
    // ==================================

    class Factory(
        private val userRepository: UserRepository,
        private val reportRepository: ReportRepository,
        private val authRepository: AuthRepository,
        private val notificationPreferences: NotificationPreferences,
        private val userId: String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (
                modelClass.isAssignableFrom(
                    ProfileViewModel::class.java
                )
            ) {
                return ProfileViewModel(
                    userRepository,
                    reportRepository,
                    authRepository,
                    notificationPreferences,
                    userId
                ) as T
            }

            throw IllegalArgumentException(
                "ViewModel tidak dikenal: ${modelClass.name}"
            )
        }
    }
}