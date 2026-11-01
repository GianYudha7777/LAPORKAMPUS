package com.example.laporkampus.ui.navigation

object Routes {

    // Autentikasi dan awal aplikasi.
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val ADMIN_LOGIN = "admin_login"
    const val REGISTER = "register"

    // Mahasiswa.
    const val HOME = "home"
    const val HISTORY = "history"
    const val CREATE_REPORT = "create_report"
    const val PICK_LOCATION = "pick_location"

    const val DETAIL = "detail/{reportId}"

    // Profil.
    const val PROFILE = "profile"

    // Admin.
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_REPORTS = "admin_reports"

    const val ADMIN_REVIEW = "admin_review/{reportId}"

    // Membuat route detail berdasarkan ID laporan.
    fun detail(reportId: String): String {
        return "detail/$reportId"
    }

    // Membuat route review admin berdasarkan ID laporan.
    fun adminReview(reportId: String): String {
        return "admin_review/$reportId"
    }
    const val FORGOT_PASSWORD = "forgot_password"
    const val EDIT_PROFILE = "edit_profile"
    const val NOTIFICATION_SETTINGS = "notification_settings"
    const val HELP = "help"
}