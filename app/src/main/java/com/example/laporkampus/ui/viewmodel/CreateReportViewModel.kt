package com.example.laporkampus.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.repository.AuthRepository
import com.example.laporkampus.data.repository.FirestoreReportRepository
import com.example.laporkampus.data.repository.ReportRepository
import com.example.laporkampus.data.repository.UserRepository
import com.example.laporkampus.util.ReportImageCompressor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class CreateReportUiState(
    val judul: String = "",
    val judulError: String? = null,
    val deskripsi: String = "",
    val deskripsiError: String? = null,
    val kategori: String = "",
    val kategoriError: String? = null,
    val namaLokasi: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val lokasiError: String? = null,
    val fotoUri: Uri? = null,
    val fotoMainFile: File? = null,
    val fotoThumbFile: File? = null,
    val isCompressingFoto: Boolean = false,
    val fotoError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val createdReportId: String? = null,
    val validatedReport: Report? = null
)

class CreateReportViewModel(
    private val reportRepository: ReportRepository = FirestoreReportRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    val availableCategories = listOf(
        "AC",
        "Lampu",
        "WiFi",
        "Kursi",
        "Toilet",
        "Proyektor",
        "Kebersihan",
        "Lainnya"
    )

    fun onJudulChanged(newJudul: String) {
        _uiState.update {
            it.copy(
                judul = newJudul,
                judulError = null,
                generalError = null
            )
        }
    }

    fun onDeskripsiChanged(newDeskripsi: String) {
        _uiState.update {
            it.copy(
                deskripsi = newDeskripsi,
                deskripsiError = null,
                generalError = null
            )
        }
    }

    fun onKategoriSelected(newKategori: String) {
        _uiState.update {
            it.copy(
                kategori = newKategori,
                kategoriError = null,
                generalError = null
            )
        }
    }

    fun setLocation(namaLokasi: String, lat: Double? = null, lng: Double? = null) {
        _uiState.update {
            it.copy(
                namaLokasi = namaLokasi,
                lat = lat,
                lng = lng,
                lokasiError = null,
                generalError = null
            )
        }
    }

    fun createCameraTempUri(context: Context): Uri? {
        return try {
            val cacheDir = File(context.cacheDir, "report_images").apply {
                if (!exists()) mkdirs()
            }
            val tempFile = File(cacheDir, "temp_camera_${UUID.randomUUID().toString().take(8)}.jpg")
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )
        } catch (e: Exception) {
            _uiState.update {
                it.copy(fotoError = "Gagal menyiapkan penyimpanan kamera: ${e.localizedMessage}")
            }
            null
        }
    }

    fun onFotoSelected(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCompressingFoto = true,
                    fotoError = null
                )
            }

            val result = ReportImageCompressor.compressImage(context, uri)

            result.onSuccess { compressed ->
                _uiState.update { state ->
                    state.copy(
                        fotoUri = Uri.fromFile(compressed.mainFile),
                        fotoMainFile = compressed.mainFile,
                        fotoThumbFile = compressed.thumbFile,
                        isCompressingFoto = false,
                        fotoError = null
                    )
                }
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isCompressingFoto = false,
                        fotoError = "Gagal memproses gambar: ${error.localizedMessage ?: "Format tidak didukung"}"
                    )
                }
            }
        }
    }

    fun removeFoto() {
        val mainFile = _uiState.value.fotoMainFile
        val thumbFile = _uiState.value.fotoThumbFile

        _uiState.update {
            it.copy(
                fotoUri = null,
                fotoMainFile = null,
                fotoThumbFile = null,
                fotoError = null,
                isCompressingFoto = false
            )
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                mainFile?.delete()
                thumbFile?.delete()
            } catch (_: Exception) {}
        }
    }

    fun submitReport(onSuccess: (reportId: String) -> Unit) {
        val currentState = _uiState.value

        if (currentState.isLoading) return

        // 1. Validasi Formulir
        var hasError = false
        var judulErr: String? = null
        var deskripsiErr: String? = null
        var kategoriErr: String? = null
        var lokasiErr: String? = null

        if (currentState.judul.trim().isBlank()) {
            judulErr = "Judul laporan wajib diisi."
            hasError = true
        }

        if (currentState.deskripsi.trim().isBlank()) {
            deskripsiErr = "Deskripsi kerusakan wajib diisi."
            hasError = true
        }

        if (currentState.kategori.trim().isBlank()) {
            kategoriErr = "Kategori fasilitas wajib dipilih."
            hasError = true
        }

        if (currentState.namaLokasi.trim().isBlank()) {
            lokasiErr = "Lokasi fasilitas wajib dipilih."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    judulError = judulErr,
                    deskripsiError = deskripsiErr,
                    kategoriError = kategoriErr,
                    lokasiError = lokasiErr,
                    generalError = "Mohon lengkapi seluruh bidang formulir yang wajib diisi."
                )
            }
            return
        }

        // 2. Cek Sesi Login User
        val currentUid = authRepository.currentUserId()
        if (currentUid.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    generalError = "Sesi login tidak ditemukan. Silakan masuk terlebih dahulu."
                )
            }
            return
        }

        // 3. Simpan ke Firebase Firestore
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    generalError = null
                )
            }

            try {
                // Ambil profil pengguna dari Firestore
                val userProfile = userRepository.getProfile(currentUid)
                val pelaporNama = userProfile.nama.ifBlank {
                    authRepository.currentDisplayName().orEmpty().ifBlank { "Mahasiswa" }
                }

                // Encode berkas foto utama & thumbnail ke Base64 (NO_WRAP) di Dispatchers.IO
                val mainBase64 = encodeFileToBase64(currentState.fotoMainFile)
                val thumbBase64 = encodeFileToBase64(currentState.fotoThumbFile)

                val combinedBase64Size = (mainBase64?.length ?: 0) + (thumbBase64?.length ?: 0)
                val maxAllowedBase64Size = 700 * 1024 // 700 KiB

                if (combinedBase64Size > maxAllowedBase64Size) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "Ukuran gambar terlalu besar (${combinedBase64Size / 1024} KiB). Batas maksimum adalah 700 KiB."
                        )
                    }
                    return@launch
                }

                val draftReport = Report(
                    judul = currentState.judul.trim(),
                    deskripsi = currentState.deskripsi.trim(),
                    kategori = currentState.kategori,
                    namaLokasi = currentState.namaLokasi.trim(),
                    lat = currentState.lat,
                    lng = currentState.lng,
                    fotoUrl = null,
                    fotoThumbUrl = null,
                    fotoBase64 = mainBase64,
                    fotoThumbBase64 = thumbBase64,
                    status = ReportStatus.MENUNGGU,
                    pelaporId = currentUid,
                    pelaporNama = pelaporNama,
                    createdAtMillis = System.currentTimeMillis(),
                    updatedAtMillis = System.currentTimeMillis()
                )

                val result = reportRepository.createReport(draftReport)

                result.onSuccess { newReportId ->
                    // Hapus file sementara setelah berhasil disimpan
                    try {
                        currentState.fotoMainFile?.delete()
                        currentState.fotoThumbFile?.delete()
                    } catch (_: Exception) {}

                    _uiState.update {
                        CreateReportUiState(
                            isSuccess = true,
                            createdReportId = newReportId,
                            validatedReport = draftReport.copy(id = newReportId)
                        )
                    }

                    withContext(Dispatchers.Main) {
                        onSuccess(newReportId)
                    }
                }.onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = exception.localizedMessage ?: "Gagal mengirimkan laporan."
                        )
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = e.localizedMessage ?: "Gagal mengambil data profil pelapor."
                    )
                }
            }
        }
    }

    private fun encodeFileToBase64(file: File?): String? {
        if (file == null || !file.exists() || file.length() == 0L) return null
        return try {
            val bytes = file.readBytes()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun clearError() {
        _uiState.update {
            it.copy(generalError = null)
        }
    }

    class Factory(
        private val reportRepository: ReportRepository,
        private val authRepository: AuthRepository,
        private val userRepository: UserRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CreateReportViewModel::class.java)) {
                return CreateReportViewModel(
                    reportRepository,
                    authRepository,
                    userRepository
                ) as T
            }
            throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}
