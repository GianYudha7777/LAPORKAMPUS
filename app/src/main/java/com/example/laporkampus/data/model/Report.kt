package com.example.laporkampus.data.model

data class Report(

    val id: String = "",

    val judul: String = "",

    val deskripsi: String = "",

    val kategori: String = "Lainnya",

    val fotoUrl: String? = null,

    val fotoThumbUrl: String? = null,

    val fotoBase64: String? = null,

    val fotoThumbBase64: String? = null,

    val lat: Double? = null,

    val lng: Double? = null,

    val namaLokasi: String = "",

    val status: ReportStatus = ReportStatus.MENUNGGU,

    val pelaporId: String = "",

    val pelaporNama: String = "",

    // Timestamp disimpan sebagai milidetik.
    val createdAtMillis: Long = System.currentTimeMillis(),

    val updatedAtMillis: Long = System.currentTimeMillis(),

    val catatanAdminTerakhir: String? = null,

    val jumlahDukungan: Int = 0
)