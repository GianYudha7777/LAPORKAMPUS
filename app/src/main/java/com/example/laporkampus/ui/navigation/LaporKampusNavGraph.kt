package com.example.laporkampus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.laporkampus.LaporKampusApplication
import com.example.laporkampus.data.repository.DemoReportRepository
import com.example.laporkampus.ui.home.HomeScreen
import com.example.laporkampus.ui.home.HomeViewModel
import com.example.laporkampus.ui.history.HistoryScreen
import com.example.laporkampus.ui.history.HistoryViewModel
import com.example.laporkampus.ui.splash.SplashScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LaporKampusNavGraph() {

    val navController = rememberNavController()

    val context = LocalContext.current

    val application = context.applicationContext
            as LaporKampusApplication

    val reportRepository = application.reportRepository

    // ID demo digunakan ketika Firebase belum dikonfigurasi.
    val currentUserId = remember {
        try {
            FirebaseAuth.getInstance().currentUser?.uid
                ?: DemoReportRepository.DEMO_USER_ID
        } catch (_: Exception) {
            DemoReportRepository.DEMO_USER_ID
        }
    }

    val currentUserName = remember {
        try {
            FirebaseAuth.getInstance()
                .currentUser
                ?.displayName
                ?.takeIf { it.isNotBlank() }
                ?: "Mahasiswa"
        } catch (_: Exception) {
            "Mahasiswa"
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {

        // ==================================
        // SPLASH
        // ==================================

        composable(Routes.SPLASH) {

            SplashScreen(
                onFinished = { destination ->

                    navController.navigate(destination) {

                        popUpTo(Routes.SPLASH) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // ==================================
        // LOGIN MAHASISWA
        // ==================================

        composable(Routes.LOGIN) {

            FeaturePlaceholderScreen(
                title = "Login Mahasiswa",
                description = "Halaman Login dikerjakan oleh Mahasiswa 2.",
                actions = listOf(

                    PlaceholderAction(
                        label = "Preview Beranda Mahasiswa"
                    ) {
                        navController.navigate(Routes.HOME)
                    },

                    PlaceholderAction(
                        label = "Daftar Akun"
                    ) {
                        navController.navigate(Routes.REGISTER)
                    },

                    PlaceholderAction(
                        label = "Masuk sebagai Admin"
                    ) {
                        navController.navigate(Routes.ADMIN_LOGIN)
                    }
                )
            )
        }

        // ==================================
        // REGISTER
        // ==================================

        composable(Routes.REGISTER) {

            FeaturePlaceholderScreen(
                title = "Daftar Akun",
                description = "Halaman Register dikerjakan oleh Mahasiswa 2.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Kembali ke Login"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }

        // ==================================
        // LOGIN ADMIN
        // ==================================

        composable(Routes.ADMIN_LOGIN) {

            FeaturePlaceholderScreen(
                title = "Login Admin",
                description = "Autentikasi Admin dikerjakan oleh Mahasiswa 2.",
                actions = listOf(

                    PlaceholderAction(
                        label = "Preview Dashboard Admin"
                    ) {
                        navController.navigate(
                            Routes.ADMIN_DASHBOARD
                        )
                    },

                    PlaceholderAction(
                        label = "Kembali"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }

        // ==================================
        // HOME
        // ==================================

        composable(Routes.HOME) {

            val homeViewModel: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    reportRepository
                )
            )

            HomeScreen(
                navController = navController,
                viewModel = homeViewModel,
                userName = currentUserName
            )
        }

        // ==================================
        // HISTORY
        // ==================================

        composable(Routes.HISTORY) {

            val historyViewModel: HistoryViewModel = viewModel(
                factory = HistoryViewModel.Factory(
                    reportRepository,
                    currentUserId
                )
            )

            HistoryScreen(
                navController = navController,
                viewModel = historyViewModel
            )
        }

        // ==================================
        // PROFILE
        // ==================================

        composable(Routes.PROFILE) {

            FeaturePlaceholderScreen(
                title = "Profil",
                description = "Halaman profil dikerjakan oleh Mahasiswa 2.",
                actions = listOf(

                    PlaceholderAction(
                        label = "Kembali ke Beranda"
                    ) {
                        navController.navigate(Routes.HOME)
                    },

                    PlaceholderAction(
                        label = "Kembali ke Riwayat"
                    ) {
                        navController.navigate(Routes.HISTORY)
                    }
                )
            )
        }

        // ==================================
        // CREATE REPORT
        // ==================================

        composable(Routes.CREATE_REPORT) {

            FeaturePlaceholderScreen(
                title = "Buat Laporan",
                description = "Halaman pembuatan laporan dikerjakan oleh Mahasiswa 3.",
                actions = listOf(

                    PlaceholderAction(
                        label = "Pilih Lokasi"
                    ) {
                        navController.navigate(
                            Routes.PICK_LOCATION
                        )
                    },

                    PlaceholderAction(
                        label = "Kembali ke Beranda"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }

        // ==================================
        // PICK LOCATION
        // ==================================

        composable(Routes.PICK_LOCATION) {

            FeaturePlaceholderScreen(
                title = "Pilih Lokasi",
                description = "Peta dan pemilihan lokasi dikerjakan oleh Mahasiswa 3.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Kembali ke Formulir"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }

        // ==================================
        // DETAIL REPORT
        // ==================================

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("reportId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val reportId = backStackEntry.arguments
                ?.getString("reportId")
                .orEmpty()

            FeaturePlaceholderScreen(
                title = "Detail Laporan",
                description = "ID laporan: $reportId\nHalaman detail dikerjakan oleh Mahasiswa 4.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Kembali"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }

        // ==================================
        // ADMIN DASHBOARD
        // ==================================

        composable(Routes.ADMIN_DASHBOARD) {

            FeaturePlaceholderScreen(
                title = "Dashboard Admin",
                description = "Dashboard Admin dikerjakan oleh Mahasiswa 5.",
                actions = listOf(

                    PlaceholderAction(
                        label = "Lihat Semua Laporan"
                    ) {
                        navController.navigate(
                            Routes.ADMIN_REPORTS
                        )
                    },

                    PlaceholderAction(
                        label = "Profil Admin"
                    ) {
                        navController.navigate(
                            Routes.PROFILE
                        )
                    }
                )
            )
        }

        // ==================================
        // ADMIN REPORTS
        // ==================================

        composable(Routes.ADMIN_REPORTS) {

            FeaturePlaceholderScreen(
                title = "Semua Laporan",
                description = "Daftar dan filter laporan Admin dikerjakan oleh Mahasiswa 5.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Kembali ke Dashboard"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }

        // ==================================
        // ADMIN REVIEW
        // ==================================

        composable(
            route = Routes.ADMIN_REVIEW,
            arguments = listOf(
                navArgument("reportId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val reportId = backStackEntry.arguments
                ?.getString("reportId")
                .orEmpty()

            FeaturePlaceholderScreen(
                title = "Tinjau Laporan",
                description = "ID laporan: $reportId\nHalaman review dikerjakan oleh Mahasiswa 5.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Kembali"
                    ) {
                        navController.popBackStack()
                    }
                )
            )
        }
    }
}