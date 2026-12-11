package com.example.laporkampus.data.repository

import com.example.laporkampus.data.model.Report
import com.example.laporkampus.data.model.ReportStatus
import com.example.laporkampus.data.model.ReportStatusHistory
import com.example.laporkampus.data.model.ReportsSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class DemoReportRepository : ReportRepository {

    companion object {
        const val DEMO_USER_ID = "demo-mahasiswa-001"
    }

    private val demoReports = listOf(

        Report(
            id = "report-001",
            judul = "AC rusak di ruang kelas",
            deskripsi = "AC tidak dingin dan mengeluarkan suara berisik.",
            kategori = "AC",
            namaLokasi = "Gedung A, Ruang 201",
            status = ReportStatus.MENUNGGU,
            pelaporId = DEMO_USER_ID,
            pelaporNama = "Aulia",
            createdAtMillis = System.currentTimeMillis() - 2 * 60 * 60 * 1000
        ),

        Report(
            id = "report-002",
            judul = "Lampu lab mati",
            deskripsi = "Beberapa lampu di laboratorium tidak menyala.",
            kategori = "Lampu",
            namaLokasi = "Lab Komputer 2",
            status = ReportStatus.DIPROSES,
            pelaporId = DEMO_USER_ID,
            pelaporNama = "Aulia",
            createdAtMillis = System.currentTimeMillis() - 5 * 60 * 60 * 1000
        ),

        Report(
            id = "report-003",
            judul = "WiFi lemot",
            deskripsi = "Koneksi internet sangat lambat.",
            kategori = "WiFi",
            namaLokasi = "Perpustakaan Lt. 1",
            status = ReportStatus.SELESAI,
            pelaporId = "mahasiswa-lain",
            pelaporNama = "Budi",
            createdAtMillis = System.currentTimeMillis() - 26 * 60 * 60 * 1000,
            catatanAdminTerakhir = "Koneksi jaringan sudah diperbaiki."
        ),

        Report(
            id = "report-004",
            judul = "Kursi patah",
            deskripsi = "Salah satu kursi di ruang kelas mengalami kerusakan.",
            kategori = "Kursi",
            namaLokasi = "Gedung B, Ruang 105",
            status = ReportStatus.MENUNGGU,
            pelaporId = DEMO_USER_ID,
            pelaporNama = "Aulia",
            createdAtMillis = System.currentTimeMillis() - 50 * 60 * 60 * 1000
        ),

        Report(
            id = "report-005",
            judul = "Laporan toilet ganda",
            deskripsi = "Laporan dengan masalah yang sama sudah pernah dikirim.",
            kategori = "Toilet",
            namaLokasi = "Gedung C Lt. 2",
            status = ReportStatus.DITOLAK,
            pelaporId = "mahasiswa-lain",
            pelaporNama = "Budi",
            createdAtMillis = System.currentTimeMillis() - 72 * 60 * 60 * 1000,
            catatanAdminTerakhir = "Laporan ini merupakan laporan duplikat."
        )
    )

    override fun observeAllReports(): Flow<ReportsSnapshot> {
        return flowOf(
            ReportsSnapshot(
                reports = demoReports.sortedByDescending {
                    it.createdAtMillis
                },
                isFromCache = false
            )
        )
    }

    override fun observeMyReports(
        pelaporId: String
    ): Flow<ReportsSnapshot> {
        return flowOf(
            ReportsSnapshot(
                reports = demoReports
                    .filter { it.pelaporId == pelaporId }
                    .sortedByDescending { it.createdAtMillis },
                isFromCache = false
            )
        )
    }

    override fun observeReportById(reportId: String): Flow<Report?> {
        return flowOf(demoReports.find { it.id == reportId })
    }

    override fun observeReportHistory(reportId: String): Flow<List<ReportStatusHistory>> {
        return flowOf(emptyList())
    }

    override suspend fun createReport(
        report: Report
    ): Result<String> {
        val generatedId = "report-${System.currentTimeMillis()}"
        return Result.success(generatedId)
    }

    override suspend fun updateReportStatus(
        reportId: String,
        statusBaru: ReportStatus,
        catatan: String?,
        adminId: String,
        adminNama: String
    ): Result<Unit> {
        return runCatching {
            if (reportId.isBlank()) throw IllegalArgumentException("Report ID tidak boleh kosong.")
            if (adminId.isBlank()) throw IllegalArgumentException("Admin ID tidak boleh kosong.")
            if (adminNama.isBlank()) throw IllegalArgumentException("Nama admin tidak boleh kosong.")
            val report = demoReports.find { it.id == reportId }
                ?: throw IllegalStateException("Laporan dengan ID '$reportId' tidak ditemukan.")
            if (report.status == statusBaru) {
                throw IllegalStateException("Status baru ($statusBaru) tidak boleh sama dengan status saat ini (${report.status}).")
            }
            Unit
        }
    }
}