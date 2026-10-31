package com.example.laporkampus.data.repository

import com.example.laporkampus.data.model.Report
import kotlinx.coroutines.flow.Flow

interface ReportRepository {

    // Mengamati seluruh laporan untuk halaman Beranda.
    fun observeAllReports(): Flow<List<Report>>

    // Mengamati laporan milik mahasiswa untuk halaman Riwayat.
    fun observeMyReports(
        pelaporId: String
    ): Flow<List<Report>>
}