package com.example.laporkampus.data.repository

import com.example.laporkampus.data.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    private val usersCollection =
        firestore.collection("users")

    // Membuat profil baru setelah akun Firebase Auth berhasil dibuat.
    suspend fun createProfile(
        profile: UserProfile
    ) {

        usersCollection
            .document(profile.uid)
            .set(profile.toMap())
            .await()
    }

    // Mengambil profil pengguna berdasarkan UID.
    suspend fun getProfile(
        uid: String
    ): UserProfile {

        val document = usersCollection
            .document(uid)
            .get()
            .await()

        if (!document.exists()) {
            throw Exception(
                "Data profil pengguna tidak ditemukan."
            )
        }

        return UserProfile(
            uid = uid,
            nama = document.getString("nama") ?: "",
            nim = document.getString("nim") ?: "",
            email = document.getString("email") ?: "",
            role = document.getString("role")
                ?: UserProfile.ROLE_MAHASISWA
        )
    }

    // Memperbarui nama dan NIM tanpa mengubah role.
    suspend fun updateProfile(
        uid: String,
        nama: String,
        nim: String
    ) {

        usersCollection
            .document(uid)
            .update(
                mapOf(
                    "nama" to nama.trim(),
                    "nim" to nim.trim()
                )
            )
            .await()
    }
}