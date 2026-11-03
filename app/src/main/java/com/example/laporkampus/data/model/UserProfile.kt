package com.example.laporkampus.data.model

data class UserProfile(

    val uid: String = "",

    val nama: String = "",

    val nim: String = "",

    val email: String = "",

    val role: String = ROLE_MAHASISWA

) {

    companion object {

        const val ROLE_MAHASISWA = "mahasiswa"
        const val ROLE_ADMIN = "admin"
    }

    // Konversi ke format dokumen Firestore.
    fun toMap(): Map<String, Any> {
        return mapOf(
            "uid" to uid,
            "nama" to nama,
            "nim" to nim,
            "email" to email,
            "role" to role
        )
    }
}