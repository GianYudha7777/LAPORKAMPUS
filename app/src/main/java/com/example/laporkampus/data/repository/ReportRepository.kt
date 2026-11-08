package com.example.laporkampus.data.repository

import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportsSnapshot
import kotlinx.coroutines.flow.Flow

interface ReportRepository {

    // Mengamati seluruh laporan untuk halaman Beranda.
    fun observeAllReports(): Flow<ReportsSnapshot>

    // Mengamati laporan milik mahasiswa untuk halaman Riwayat.
    fun observeMyReports(
        pelaporId: String
    ): Flow<ReportsSnapshot>

    // Menyimpan laporan baru ke Cloud Firestore.
    suspend fun createReport(
        report: Report
    ): Result<String>
}