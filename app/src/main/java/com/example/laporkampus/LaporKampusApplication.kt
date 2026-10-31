package com.example.laporkampus

import android.app.Application
import com.example.laporkampus.data.repository.DemoReportRepository
import com.example.laporkampus.data.repository.ReportRepository

class LaporKampusApplication : Application() {

    lateinit var reportRepository: ReportRepository
        private set

    override fun onCreate() {
        super.onCreate()

        // Repository demo sementara.
        // Nanti diganti dengan FirestoreReportRepository dari Anggota 4.
        reportRepository = DemoReportRepository()
    }
}