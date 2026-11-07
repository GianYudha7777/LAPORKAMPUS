package com.example.laporkampus.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.Report
import com.example.laporkampus.util.ReportImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Objek draft sementara yang menampung data formulir Create Report
 * sebelum dihubungkan ke repository/Firestore.
 */
data class CreateReportDraft(
    val judul: String = "",
    val deskripsi: String = "",
    val kategori: String = "",
    val namaLokasi: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val photoBytes: ByteArray? = null,
    val thumbnailBytes: ByteArray? = null
) {
    fun toReport(
        pelaporId: String = "",
        pelaporNama: String = "",
        fotoBase64: String? = null,
        fotoThumbBase64: String? = null
    ): Report {
        return Report(
            judul = judul.trim(),
            deskripsi = deskripsi.trim(),
            kategori = kategori,
            namaLokasi = namaLokasi.trim(),
            lat = lat,
            lng = lng,
            fotoBase64 = fotoBase64,
            fotoThumbBase64 = fotoThumbBase64,
            pelaporId = pelaporId,
            pelaporNama = pelaporNama
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CreateReportDraft

        if (judul != other.judul) return false
        if (deskripsi != other.deskripsi) return false
        if (kategori != other.kategori) return false
        if (namaLokasi != other.namaLokasi) return false
        if (lat != other.lat) return false
        if (lng != other.lng) return false
        if (photoBytes != null) {
            if (other.photoBytes == null) return false
            if (!photoBytes.contentEquals(other.photoBytes)) return false
        } else if (other.photoBytes != null) return false
        if (thumbnailBytes != null) {
            if (other.thumbnailBytes == null) return false
            if (!thumbnailBytes.contentEquals(other.thumbnailBytes)) return false
        } else if (other.thumbnailBytes != null) return false

        return true
    }

    override fun hashCode(): Int {
        var result = judul.hashCode()
        result = 31 * result + deskripsi.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + namaLokasi.hashCode()
        result = 31 * result + (lat?.hashCode() ?: 0)
        result = 31 * result + (lng?.hashCode() ?: 0)
        result = 31 * result + (photoBytes?.contentHashCode() ?: 0)
        result = 31 * result + (thumbnailBytes?.contentHashCode() ?: 0)
        return result
    }
}

/**
 * State UI untuk halaman Create Report.
 */
data class CreateReportUiState(
    val judul: String = "",
    val deskripsi: String = "",
    val kategori: String = "",
    val namaLokasi: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val selectedPhotoUri: Uri? = null,
    val photoPreviewBitmap: Bitmap? = null,
    val photoBytes: ByteArray? = null,
    val thumbnailBytes: ByteArray? = null,
    val isCompressingPhoto: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val judulError: String? = null,
    val deskripsiError: String? = null,
    val kategoriError: String? = null,
    val lokasiError: String? = null,
    val photoError: String? = null,
    val lastCreatedDraft: CreateReportDraft? = null
) {
    val hasPhoto: Boolean
        get() = photoPreviewBitmap != null || photoBytes != null || selectedPhotoUri != null

    val hasLocation: Boolean
        get() = namaLokasi.isNotBlank() && latitude != null && longitude != null

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as CreateReportUiState

        if (judul != other.judul) return false
        if (deskripsi != other.deskripsi) return false
        if (kategori != other.kategori) return false
        if (namaLokasi != other.namaLokasi) return false
        if (latitude != other.latitude) return false
        if (longitude != other.longitude) return false
        if (selectedPhotoUri != other.selectedPhotoUri) return false
        if (photoPreviewBitmap != other.photoPreviewBitmap) return false
        if (photoBytes != null) {
            if (other.photoBytes == null) return false
            if (!photoBytes.contentEquals(other.photoBytes)) return false
        } else if (other.photoBytes != null) return false
        if (thumbnailBytes != null) {
            if (other.thumbnailBytes == null) return false
            if (!thumbnailBytes.contentEquals(other.thumbnailBytes)) return false
        } else if (other.thumbnailBytes != null) return false
        if (isCompressingPhoto != other.isCompressingPhoto) return false
        if (isLoading != other.isLoading) return false
        if (errorMessage != other.errorMessage) return false
        if (isSuccess != other.isSuccess) return false
        if (judulError != other.judulError) return false
        if (deskripsiError != other.deskripsiError) return false
        if (kategoriError != other.kategoriError) return false
        if (lokasiError != other.lokasiError) return false
        if (photoError != other.photoError) return false
        if (lastCreatedDraft != other.lastCreatedDraft) return false

        return true
    }

    override fun hashCode(): Int {
        var result = judul.hashCode()
        result = 31 * result + deskripsi.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + namaLokasi.hashCode()
        result = 31 * result + (latitude?.hashCode() ?: 0)
        result = 31 * result + (longitude?.hashCode() ?: 0)
        result = 31 * result + (selectedPhotoUri?.hashCode() ?: 0)
        result = 31 * result + (photoPreviewBitmap?.hashCode() ?: 0)
        result = 31 * result + (photoBytes?.contentHashCode() ?: 0)
        result = 31 * result + (thumbnailBytes?.contentHashCode() ?: 0)
        result = 31 * result + isCompressingPhoto.hashCode()
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + isSuccess.hashCode()
        result = 31 * result + (judulError?.hashCode() ?: 0)
        result = 31 * result + (deskripsiError?.hashCode() ?: 0)
        result = 31 * result + (kategoriError?.hashCode() ?: 0)
        result = 31 * result + (lokasiError?.hashCode() ?: 0)
        result = 31 * result + (photoError?.hashCode() ?: 0)
        result = 31 * result + (lastCreatedDraft?.hashCode() ?: 0)
        return result
    }
}

/**
 * ViewModel untuk mengelola alur dan state pembuatan laporan baru.
 */
class CreateReportViewModel : ViewModel() {

    companion object {
        val AVAILABLE_CATEGORIES = listOf(
            "AC",
            "Lampu",
            "WiFi",
            "Kursi",
            "Toilet",
            "Proyektor",
            "Kebersihan",
            "Lainnya"
        )
    }

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    // Kebijakan foto: default false (opsional) karena spesifikasi project belum menetapkan foto wajib
    var isPhotoRequired: Boolean = false

    fun updateJudul(value: String) {
        _uiState.update {
            it.copy(
                judul = value,
                judulError = if (value.isNotBlank()) null else it.judulError
            )
        }
    }

    fun updateDeskripsi(value: String) {
        _uiState.update {
            it.copy(
                deskripsi = value,
                deskripsiError = if (value.isNotBlank()) null else it.deskripsiError
            )
        }
    }

    fun updateKategori(value: String) {
        _uiState.update {
            it.copy(
                kategori = value,
                kategoriError = if (value.isNotBlank()) null else it.kategoriError
            )
        }
    }

    fun updateLokasi(namaLokasi: String, lat: Double?, lng: Double?) {
        _uiState.update {
            it.copy(
                namaLokasi = namaLokasi,
                latitude = lat,
                longitude = lng,
                lokasiError = if (namaLokasi.isNotBlank() && lat != null && lng != null) null else it.lokasiError
            )
        }
    }

    fun onPhotoSelected(uri: Uri, context: Context) {
        _uiState.update {
            it.copy(
                selectedPhotoUri = uri,
                isCompressingPhoto = true,
                photoError = null,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = ReportImageCompressor.compressFromUri(context, uri)
            result.onSuccess { compressed ->
                _uiState.update {
                    it.copy(
                        photoPreviewBitmap = compressed.previewBitmap,
                        photoBytes = compressed.mainImageBytes,
                        thumbnailBytes = compressed.thumbnailBytes,
                        isCompressingPhoto = false,
                        photoError = null
                    )
                }
            }.onFailure { error ->
                Log.e("CreateReportViewModel", "Gagal memproses gambar untuk URI $uri: ${error.message}", error)
                _uiState.update {
                    it.copy(
                        isCompressingPhoto = false,
                        photoError = "Foto tidak dapat diproses. Silakan coba pilih atau ambil foto kembali.",
                        selectedPhotoUri = null,
                        photoPreviewBitmap = null,
                        photoBytes = null,
                        thumbnailBytes = null
                    )
                }
            }
        }
    }

    fun onPhotoRemoved() {
        _uiState.update {
            it.copy(
                selectedPhotoUri = null,
                photoPreviewBitmap = null,
                photoBytes = null,
                thumbnailBytes = null,
                photoError = null
            )
        }
    }

    fun onPhotoActionFailed(message: String) {
        _uiState.update {
            it.copy(
                photoError = message
            )
        }
    }

    fun validateForm(): Boolean {
        val state = _uiState.value

        var isValid = true
        var judulErr: String? = null
        var deskripsiErr: String? = null
        var kategoriErr: String? = null
        var lokasiErr: String? = null
        var photoErr: String? = null

        // 1. Validasi judul
        if (state.judul.isBlank()) {
            judulErr = "Judul laporan tidak boleh kosong"
            isValid = false
        }

        // 2. Validasi deskripsi
        if (state.deskripsi.isBlank()) {
            deskripsiErr = "Deskripsi laporan tidak boleh kosong"
            isValid = false
        }

        // 3. Validasi kategori
        if (state.kategori.isBlank()) {
            kategoriErr = "Kategori laporan wajib dipilih"
            isValid = false
        }

        // 4. Validasi lokasi
        if (state.namaLokasi.isBlank() || state.latitude == null || state.longitude == null) {
            lokasiErr = "Lokasi fasilitas harus ditentukan"
            isValid = false
        } else {
            // Validasi rentang koordinat (-90..90 dan -180..180)
            val lat = state.latitude
            val lng = state.longitude
            if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) {
                lokasiErr = "Koordinat tidak valid (Lat: -90 s/d 90, Lng: -180 s/d 180)"
                isValid = false
            }
        }

        // 5. Validasi foto jika diwajibkan oleh spesifikasi
        if (isPhotoRequired && !state.hasPhoto) {
            photoErr = "Foto bukti laporan wajib disertakan"
            isValid = false
        }

        _uiState.update {
            it.copy(
                judulError = judulErr,
                deskripsiError = deskripsiErr,
                kategoriError = kategoriErr,
                lokasiError = lokasiErr,
                photoError = photoErr ?: it.photoError,
                errorMessage = if (!isValid) "Harap periksa dan lengkapi kolom yang wajib diisi." else null
            )
        }

        return isValid
    }

    fun submitReport() {
        if (!validateForm()) return

        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        // Siapkan CreateReportDraft sebagai data sementara dari formulir
        val draft = CreateReportDraft(
            judul = state.judul.trim(),
            deskripsi = state.deskripsi.trim(),
            kategori = state.kategori,
            namaLokasi = state.namaLokasi.trim(),
            lat = state.latitude,
            lng = state.longitude,
            photoBytes = state.photoBytes,
            thumbnailBytes = state.thumbnailBytes
        )

        // Pada tahap ini, jangan menghubungkan ke Firestore / repository (sesuai batas pekerjaan tahap 1).
        // Tandai sukses dan simpan draft.
        _uiState.update {
            it.copy(
                isLoading = false,
                isSuccess = true,
                lastCreatedDraft = draft,
                errorMessage = null
            )
        }
    }

    fun resetState() {
        _uiState.value = CreateReportUiState()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
