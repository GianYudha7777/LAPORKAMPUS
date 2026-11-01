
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
import com.example.laporkampus.data.model.UserProfile
import com.example.laporkampus.data.repository.AuthRepository
import com.example.laporkampus.data.repository.DemoReportRepository
import com.example.laporkampus.data.repository.UserRepository

import com.example.laporkampus.ui.auth.AdminLoginScreen
import com.example.laporkampus.ui.auth.AuthViewModel
import com.example.laporkampus.ui.auth.ForgotPasswordScreen
import com.example.laporkampus.ui.auth.LoginScreen
import com.example.laporkampus.ui.auth.RegisterScreen

import com.example.laporkampus.ui.home.HomeScreen
import com.example.laporkampus.ui.home.HomeViewModel

import com.example.laporkampus.ui.history.HistoryScreen
import com.example.laporkampus.ui.history.HistoryViewModel

import com.example.laporkampus.ui.profile.EditProfileScreen
import com.example.laporkampus.ui.profile.HelpScreen
import com.example.laporkampus.ui.profile.NotificationSettingsScreen
import com.example.laporkampus.ui.profile.ProfileScreen
import com.example.laporkampus.ui.profile.ProfileViewModel

import com.example.laporkampus.ui.splash.SplashScreen
import com.example.laporkampus.util.NotificationPreferences

@Composable
fun LaporKampusNavGraph() {

    val navController = rememberNavController()

    val context = LocalContext.current

    // Repository laporan sementara yang disediakan Ben.
    val application = context.applicationContext
            as LaporKampusApplication

    val reportRepository = application.reportRepository

    // Repository autentikasi dan profil.
    val authRepository = remember {
        AuthRepository()
    }

    val userRepository = remember {
        UserRepository()
    }

    val notificationPreferences = remember {
        NotificationPreferences(context)
    }

    // Satu AuthViewModel dipakai oleh halaman login,
    // register, admin login, dan lupa password.
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(
            authRepository,
            userRepository
        )
    )

    composable(Routes.HOME) {

       // val currentUserId =
         //   authRepository.currentUserId()
           //     ?: DemoReportRepository.DEMO_USER_ID

        // val currentUserName =
           // authRepository.currentDisplayName()
             //   ?: "Mahasiswa"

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

    val currentUserName = remember {
        try {
            val currentId = authRepository.currentUserId()

            if (currentId != null) {
                userRepository
                // Nama asli diambil pada ProfileViewModel.
                "Mahasiswa"
            } else {
                "Mahasiswa"
            }
        } catch (_: Exception) {
            "Mahasiswa"
        }
    }

    // Navigasi setelah autentikasi berhasil.
    fun navigateAfterLogin(role: String) {

        val destination = when (role) {
            UserProfile.ROLE_ADMIN -> Routes.ADMIN_DASHBOARD
            else -> Routes.HOME
        }

        navController.navigate(destination) {

            popUpTo(navController.graph.id) {
                inclusive = true
            }

            launchSingleTop = true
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

            LoginScreen(
                viewModel = authViewModel,

                onLoginSuccess = { profile ->
                    navigateAfterLogin(profile.role)
                },

                onRegisterClick = {
                    navController.navigate(Routes.REGISTER)
                },

                onAdminLoginClick = {
                    navController.navigate(Routes.ADMIN_LOGIN)
                },

                onForgotPasswordClick = {
                    navController.navigate(Routes.FORGOT_PASSWORD)
                }
            )
        }

        // ==================================
        // LOGIN ADMIN
        // ==================================

        composable(Routes.ADMIN_LOGIN) {

            AdminLoginScreen(
                viewModel = authViewModel,

                onBack = {
                    navController.popBackStack()
                },

                onLoginSuccess = { profile ->
                    navigateAfterLogin(profile.role)
                }
            )
        }

        // ==================================
        // REGISTER MAHASISWA
        // ==================================

        composable(Routes.REGISTER) {

            RegisterScreen(
                viewModel = authViewModel,

                onBack = {
                    navController.popBackStack()
                },

                onLoginClick = {
                    navController.popBackStack()
                },

                onRegisterSuccess = { profile ->
                    navigateAfterLogin(profile.role)
                }
            )
        }

        // ==================================
        // LUPA PASSWORD
        // ==================================

        composable(Routes.FORGOT_PASSWORD) {

            ForgotPasswordScreen(
                viewModel = authViewModel,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // HOME MAHASISWA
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
        // HISTORY MAHASISWA
        // ==================================

        composable(Routes.HISTORY) {

            val currentUserId =
                authRepository.currentUserId()
                    ?: DemoReportRepository.DEMO_USER_ID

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

        composable(Routes.PROFILE) { backStackEntry ->

            val userId = authRepository.currentUserId()
                .orEmpty()

            val profileViewModel: ProfileViewModel = viewModel(
                backStackEntry,
                factory = ProfileViewModel.Factory(
                    userRepository = userRepository,
                    reportRepository = reportRepository,
                    authRepository = authRepository,
                    notificationPreferences = notificationPreferences,
                    userId = userId
                )
            )

            ProfileScreen(
                viewModel = profileViewModel,

                onNavigate = { route ->

                    if (route != Routes.PROFILE) {
                        navController.navigate(route) {
                            launchSingleTop = true
                        }
                    }
                },

                onLogout = {

                    navController.navigate(Routes.LOGIN) {

                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // ==================================
        // EDIT PROFILE
        // ==================================

        composable(Routes.EDIT_PROFILE) { entry ->

            val profileEntry = remember(entry) {
                navController.getBackStackEntry(
                    Routes.PROFILE
                )
            }

            val profileViewModel: ProfileViewModel = viewModel(
                profileEntry
            )

            EditProfileScreen(
                viewModel = profileViewModel,

                onBack = {
                    navController.popBackStack()
                },

                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // NOTIFICATION SETTINGS
        // ==================================

        composable(Routes.NOTIFICATION_SETTINGS) {

            NotificationSettingsScreen(
                preferences = notificationPreferences,

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // HELP
        // ==================================

        composable(Routes.HELP) {

            HelpScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // CREATE REPORT (ANGGOTA 3)
        // ==================================

        composable(Routes.CREATE_REPORT) {

            FeaturePlaceholderScreen(
                title = "Buat Laporan",
                description = "Halaman ini dikerjakan Mahasiswa 3.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Pilih Lokasi"
                    ) {
                        navController.navigate(
                            Routes.PICK_LOCATION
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
        // PICK LOCATION (ANGGOTA 3)
        // ==================================

        composable(Routes.PICK_LOCATION) {

            FeaturePlaceholderScreen(
                title = "Pilih Lokasi",
                description = "Peta dikerjakan Mahasiswa 3.",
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
        // DETAIL (ANGGOTA 4)
        // ==================================

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("reportId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val reportId = entry.arguments
                ?.getString("reportId")
                .orEmpty()

            FeaturePlaceholderScreen(
                title = "Detail Laporan",
                description = "ID: $reportId\nDetail dikerjakan Mahasiswa 4.",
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
        // ADMIN DASHBOARD (ANGGOTA 5)
        // ==================================

        composable(Routes.ADMIN_DASHBOARD) {

            FeaturePlaceholderScreen(
                title = "Dashboard Admin",
                description = "Dashboard dikerjakan Mahasiswa 5.",
                actions = listOf(
                    PlaceholderAction(
                        label = "Semua Laporan"
                    ) {
                        navController.navigate(
                            Routes.ADMIN_REPORTS
                        )
                    },
                    PlaceholderAction(
                        label = "Profil"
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
                description = "Daftar laporan admin dikerjakan Mahasiswa 5.",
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
        // ADMIN REVIEW
        // ==================================

        composable(
            route = Routes.ADMIN_REVIEW,
            arguments = listOf(
                navArgument("reportId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val reportId = entry.arguments
                ?.getString("reportId")
                .orEmpty()

            FeaturePlaceholderScreen(
                title = "Tinjau Laporan",
                description = "ID: $reportId\nReview dikerjakan Mahasiswa 5.",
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
