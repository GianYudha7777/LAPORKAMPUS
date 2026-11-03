package com.example.laporkampus.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.data.repository.AuthRepository
import com.example.laporkampus.data.repository.UserRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())

    val uiState = _uiState.asStateFlow()

    // ==================================
    // LOGIN MAHASISWA / ADMIN
    // ==================================

    fun login(
        email: String,
        password: String,
        expectedRole: String,
        onSuccess: (UserProfile) -> Unit
    ) {

        val cleanEmail = email.trim()

        // Validasi email.
        if (
            cleanEmail.isBlank() ||
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()
        ) {
            setError("Masukkan alamat email yang valid.")
            return
        }

        if (password.isBlank()) {
            setError("Password tidak boleh kosong.")
            return
        }

        viewModelScope.launch {

            _uiState.value = AuthUiState(
                isLoading = true
            )

            try {

                // Login melalui Firebase Authentication.
                val uid = authRepository.login(
                    email = cleanEmail,
                    password = password
                )

                // Mengambil role dari Firestore.
                val profile = userRepository.getProfile(uid)

                // Memastikan pengguna login pada halaman yang sesuai.
                if (profile.role != expectedRole) {

                    authRepository.logout()

                    setError(
                        if (expectedRole == UserProfile.ROLE_ADMIN) {
                            "Akun ini bukan akun Admin."
                        } else {
                            "Akun ini bukan akun Mahasiswa."
                        }
                    )

                    return@launch
                }

                _uiState.value = AuthUiState()

                onSuccess(profile)

            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                // Hindari sesi tersisa apabila profil gagal dibaca.
                authRepository.logout()

                setError(
                    getErrorMessage(exception, isLogin = true)
                )
            }
        }
    }

    // ==================================
    // REGISTER MAHASISWA
    // ==================================

    fun register(
        nama: String,
        nim: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: (UserProfile) -> Unit
    ) {

        val cleanNama = nama.trim()
        val cleanNim = nim.trim()
        val cleanEmail = email.trim()

        // Validasi seluruh field.
        if (
            cleanNama.isBlank() ||
            cleanNim.isBlank() ||
            cleanEmail.isBlank() ||
            password.isBlank() ||
            confirmPassword.isBlank()
        ) {
            setError("Semua kolom wajib diisi.")
            return
        }

        if (!cleanNim.all { it.isDigit() }) {
            setError("NIM hanya boleh berisi angka.")
            return
        }

        if (
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()
        ) {
            setError("Format email tidak valid.")
            return
        }

        if (password.length < 6) {
            setError("Password minimal 6 karakter.")
            return
        }

        if (password != confirmPassword) {
            setError("Konfirmasi password tidak sama.")
            return
        }

        viewModelScope.launch {

            _uiState.value = AuthUiState(
                isLoading = true
            )

            var accountCreated = false

            try {

                // Membuat akun pada Firebase Authentication.
                val uid = authRepository.register(
                    email = cleanEmail,
                    password = password
                )

                accountCreated = true

                // Seluruh akun dari halaman Register adalah mahasiswa.
                val profile = UserProfile(
                    uid = uid,
                    nama = cleanNama,
                    nim = cleanNim,
                    email = cleanEmail,
                    role = UserProfile.ROLE_MAHASISWA
                )

                // Menyimpan profil ke Firestore.
                userRepository.createProfile(profile)

                // Nama tampilan disimpan sebagai data tambahan Auth.
                // Bila update ini gagal, profil Firestore tetap menjadi sumber utama.
                try {
                    authRepository.updateDisplayName(cleanNama)
                } catch (_: Exception) {
                    // Tidak membatalkan registrasi yang sudah berhasil disimpan.
                }

                // Sesi diakhiri secara otomatis agar pengguna tidak langsung login.
                authRepository.logout()

                _uiState.value = AuthUiState(
                    successMessage = "Pendaftaran berhasil! Silakan login menggunakan email dan password yang telah didaftarkan."
                )

                onSuccess(profile)

            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                // Jika profil gagal disimpan, hapus akun baru
                // agar tidak ada akun tanpa dokumen users/{uid}.
                if (accountCreated) {

                    try {
                        authRepository.deleteCurrentAccount()
                    } catch (_: Exception) {
                        authRepository.logout()
                    }
                }

                setError(
                    getErrorMessage(exception, isLogin = false)
                )
            }
        }
    }

    // ==================================
    // LUPA PASSWORD
    // ==================================

    fun resetPassword(email: String) {

        val cleanEmail = email.trim()

        if (
            cleanEmail.isBlank() ||
            !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()
        ) {
            setError("Masukkan email yang valid.")
            return
        }

        viewModelScope.launch {

            _uiState.value = AuthUiState(
                isLoading = true
            )

            try {

                authRepository.sendPasswordReset(cleanEmail)

                _uiState.value = AuthUiState(
                    successMessage =
                        "Link reset password telah dikirim ke email."
                )

            } catch (exception: Exception) {

                if (exception is CancellationException) {
                    throw exception
                }

                setError(
                    getErrorMessage(exception)
                )
            }
        }
    }

    // ==================================
    // ERROR HANDLING
    // ==================================

    private fun getErrorMessage(
        exception: Exception,
        isLogin: Boolean = false
    ): String {

        return when (exception) {

            is FirebaseNetworkException,
            is IOException -> {
                "Tidak ada koneksi internet. Periksa jaringan kamu."
            }

            is FirebaseAuthUserCollisionException -> {
                "Email sudah terdaftar."
            }

            is FirebaseAuthWeakPasswordException -> {
                "Password terlalu lemah. Gunakan minimal 6 karakter."
            }

            is FirebaseAuthInvalidCredentialsException,
            is FirebaseAuthInvalidUserException -> {
                if (isLogin) {
                    "Email atau password salah."
                } else {
                    "Data akun tidak valid."
                }
            }

            is FirebaseFirestoreException -> {
                when (exception.code) {

                    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        "Akses ditolak. Periksa konfigurasi keamanan Firebase."

                    FirebaseFirestoreException.Code.UNAVAILABLE ->
                        "Layanan sedang tidak tersedia. Coba lagi."

                    else ->
                        "Gagal menyimpan atau membaca data pengguna."
                }
            }

            else -> {
                exception.localizedMessage
                    ?: "Terjadi kesalahan. Silakan coba lagi."
            }
        }
    }

    private fun setError(message: String) {
        _uiState.value = AuthUiState(
            errorMessage = message
        )
    }

    fun clearMessage() {
        _uiState.value = AuthUiState()
    }

    // ==================================
    // FACTORY
    // ==================================

    class Factory(
        private val authRepository: AuthRepository,
        private val userRepository: UserRepository
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (
                modelClass.isAssignableFrom(AuthViewModel::class.java)
            ) {
                return AuthViewModel(
                    authRepository,
                    userRepository
                ) as T
            }

            throw IllegalArgumentException(
                "ViewModel tidak dikenal: ${modelClass.name}"
            )
        }
    }
}