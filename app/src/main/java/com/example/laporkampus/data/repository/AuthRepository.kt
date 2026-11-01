package com.example.laporkampus.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.UserProfileChangeRequest

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    // Login menggunakan email dan password.
    suspend fun login(
        email: String,
        password: String
    ): String {

        val result = auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        return result.user?.uid
            ?: throw Exception("Pengguna tidak ditemukan.")
    }

    // Membuat akun baru.
    suspend fun register(
        email: String,
        password: String
    ): String {

        val result = auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        return result.user?.uid
            ?: throw Exception("Gagal membuat akun.")
    }

    // Mengirim email untuk reset password.
    suspend fun sendPasswordReset(
        email: String
    ) {
        auth.sendPasswordResetEmail(
            email.trim()
        ).await()
    }

    // Menghapus akun yang baru dibuat jika penyimpanan profil gagal.
    suspend fun deleteCurrentAccount() {
        auth.currentUser?.delete()?.await()
        auth.signOut()
    }

    // Mengakhiri sesi.
    fun logout() {
        auth.signOut()
    }

    // Mengambil UID pengguna yang sedang login.
    fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Mengecek apakah ada sesi login.
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }
    // Memperbarui nama tampilan pengguna di Firebase Authentication.
    suspend fun updateDisplayName(nama: String) {

        val request = UserProfileChangeRequest.Builder()
            .setDisplayName(nama)
            .build()

        auth.currentUser
            ?.updateProfile(request)
            ?.await()
    }

    // Mengambil nama tampilan pengguna yang sedang login.
    fun currentDisplayName(): String? {
        return auth.currentUser?.displayName
    }
}