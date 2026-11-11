package com.example.laporkampus.data.repository

import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.data.model.ReportsSnapshot
import kotlinx.coroutines.flow.Flow

interface ReportRepository {

    // Mengamati seluruh laporan untuk halaman Beranda.
    fun observeAllReports(): Flow<ReportsSnapshot>

    // Mengamati laporan milik mahasiswa untuk halaman Riwayat.
    fun observeMyReports(
        pelaporId: String
    ): Flow<ReportsSnapshot>

    // Mengamati satu laporan berdasarkan ID secara realtime.
    fun observeReportById(
        reportId: String
    ): Flow<Report?>

    // Mengamati riwayat perubahan status laporan secara realtime.
    fun observeReportHistory(
        reportId: String
    ): Flow<List<ReportStatusHistory>>

    // Menyimpan laporan baru ke Cloud Firestore.
    suspend fun createReport(
        report: Report
    ): Result<String>

    // Memperbarui status laporan dan mencatat riwayat perubahan status secara atomik.
    suspend fun updateReportStatus(
        reportId: String,
        statusBaru: ReportStatus,
        catatan: String?,
        adminId: String,
        adminNama: String
    ): Result<Unit>
}