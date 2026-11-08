package com.example.laporkampus.data.model

data class ReportsSnapshot(
    val reports: List<Report> = emptyList(),
    val isFromCache: Boolean = false
)
