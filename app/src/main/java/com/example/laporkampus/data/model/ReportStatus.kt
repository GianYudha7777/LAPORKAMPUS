package com.example.laporkampus.data.model

enum class ReportStatus(
    val firestoreValue: String,
    val label: String
) {

    MENUNGGU(
        firestoreValue = "menunggu",
        label = "Menunggu"
    ),

    DIPROSES(
        firestoreValue = "diproses",
        label = "Diproses"
    ),

    SELESAI(
        firestoreValue = "selesai",
        label = "Selesai"
    ),

    DITOLAK(
        firestoreValue = "ditolak",
        label = "Ditolak"
    );

    companion object {

        fun fromValue(value: String?): ReportStatus {
            return entries.firstOrNull {
                it.firestoreValue.equals(
                    value,
                    ignoreCase = true
                )
            } ?: MENUNGGU
        }

        fun fromValueOrNull(value: String?): ReportStatus? {
            if (value.isNullOrBlank()) return null
            return entries.firstOrNull {
                it.firestoreValue.equals(
                    value,
                    ignoreCase = true
                )
            }
        }
    }
}