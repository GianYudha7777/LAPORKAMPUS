package com.example.laporkampus.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    // ==================================
    // LOGIN
    // ==================================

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

    // ==================================
    // REGISTER
    // ==================================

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

    // ==================================
    // RESET PASSWORD
    // ==================================

    suspend fun sendPasswordReset(
        email: String
    ) {

        auth.sendPasswordResetEmail(
            email.trim()
        ).await()
    }

    // ==================================
    // HAPUS AKUN JIKA REGISTER GAGAL
    // ==================================

    suspend fun deleteCurrentAccount() {

        try {
            auth.currentUser?.delete()?.await()
        } finally {
            // Pastikan sesi lokal berakhir.
            auth.signOut()
        }
    }

    // ==================================
    // LOGOUT
    // ==================================

    fun logout() {
        auth.signOut()
    }

    // ==================================
    // INFORMASI PENGGUNA
    // ==================================

    fun currentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun currentDisplayName(): String? {
        return auth.currentUser?.displayName
    }

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    // ==================================
    // UPDATE DISPLAY NAME FIREBASE AUTH
    // ==================================

    suspend fun updateDisplayName(nama: String) {

        val currentUser = auth.currentUser
            ?: throw IllegalStateException(
                "Pengguna belum login."
            )

        val request = UserProfileChangeRequest.Builder()
            .setDisplayName(nama.trim())
            .build()

        currentUser.updateProfile(request).await()
    }
}