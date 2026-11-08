package com.example.laporkampus.data.model

data class ReportStatusHistory(
    val id: String = "",
    val reportId: String = "",
    val statusLama: ReportStatus = ReportStatus.MENUNGGU,
    val statusBaru: ReportStatus = ReportStatus.MENUNGGU,
    val catatan: String? = null,
    val createdBy: String = "",
    val createdByName: String = "",
    val createdAtMillis: Long = 0L
)
