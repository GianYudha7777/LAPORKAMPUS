package com.example.laporkampus

import android.app.Application
import com.example.laporkampus.data.repository.FirestoreReportRepository
import com.example.laporkampus.data.repository.ReportRepository

class LaporKampusApplication : Application() {

    lateinit var reportRepository: ReportRepository
        private set

    override fun onCreate() {
        super.onCreate()

        reportRepository = FirestoreReportRepository()
    }
}