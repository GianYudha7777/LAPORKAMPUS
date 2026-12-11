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
import com.example.laporkampus.data.repository.UserRepository

import com.example.laporkampus.ui.admin.dashboard.AdminDashboardScreen
import com.example.laporkampus.ui.admin.dashboard.AdminDashboardViewModel
import com.example.laporkampus.ui.admin.reports.AdminReportsScreen
import com.example.laporkampus.ui.admin.reports.AdminReportsViewModel
import com.example.laporkampus.ui.admin.review.AdminReviewScreen
import com.example.laporkampus.ui.admin.review.AdminReviewViewModel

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

import com.example.laporkampus.ui.detail.ReportDetailScreen
import com.example.laporkampus.ui.detail.ReportDetailViewModel
import com.example.laporkampus.ui.report.CreateReportScreen
import com.example.laporkampus.ui.report.LocationPickerScreen
import com.example.laporkampus.ui.viewmodel.CreateReportViewModel
import com.example.laporkampus.ui.splash.SplashScreen
import com.example.laporkampus.util.NotificationPreferences

@Composable
fun LaporKampusNavGraph() {

    val navController = rememberNavController()
    val context = LocalContext.current

    // Repository laporan sementara.
    val application = context.applicationContext
            as LaporKampusApplication

    val reportRepository = application.reportRepository

    // Repository autentikasi dan pengguna.
    val authRepository = AuthRepository()
    val userRepository = UserRepository()

    // Preferensi notifikasi lokal.
    val notificationPreferences = NotificationPreferences(context)

    // ViewModel autentikasi digunakan bersama oleh halaman auth.
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.Factory(
            authRepository,
            userRepository
        )
    )

    // Nama dari Firebase Authentication.
    // Jika belum tersedia, gunakan nama default.
    val currentUserName = authRepository
        .currentDisplayName()
        ?.takeIf { it.isNotBlank() }
        ?: "Mahasiswa"

    // Navigasi berdasarkan role pengguna.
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

                onRegisterSuccess = { _ ->
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.REGISTER) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ==================================
        // FORGOT PASSWORD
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

            val currentUserId = authRepository.currentUserId().orEmpty()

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

            val userId = authRepository.currentUserId().orEmpty()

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
                    val isAdmin = profileViewModel.uiState.value.profile?.role == UserProfile.ROLE_ADMIN
                    val isTopLevelTab = if (isAdmin) {
                        route == Routes.ADMIN_DASHBOARD || route == Routes.ADMIN_REPORTS || route == Routes.PROFILE
                    } else {
                        route == Routes.HOME || route == Routes.HISTORY || route == Routes.PROFILE
                    }

                    if (route != Routes.PROFILE) {
                        if (isTopLevelTab) {
                            val rootRoute = if (isAdmin) Routes.ADMIN_DASHBOARD else Routes.HOME
                            navController.navigate(route) {
                                popUpTo(rootRoute) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        } else {
                            navController.navigate(route)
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

        composable(Routes.EDIT_PROFILE) { backStackEntry ->

            val profileEntry = remember(backStackEntry) {
                navController.getBackStackEntry(
                    Routes.PROFILE
                )
            }

            val profileViewModel: ProfileViewModel = viewModel(
                viewModelStoreOwner = profileEntry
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
        // CREATE REPORT
        // ==================================

        composable(Routes.CREATE_REPORT) {

            val createReportViewModel: CreateReportViewModel = viewModel(
                factory = CreateReportViewModel.Factory(
                    reportRepository = reportRepository,
                    authRepository = authRepository,
                    userRepository = userRepository
                )
            )

            CreateReportScreen(
                viewModel = createReportViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onPickLocation = {
                    navController.navigate(Routes.PICK_LOCATION)
                },
                onSubmit = { _ ->
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ==================================
        // PICK LOCATION
        // ==================================

        composable(Routes.PICK_LOCATION) { backStackEntry ->

            val createReportEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Routes.CREATE_REPORT)
            }

            val createReportViewModel: CreateReportViewModel = viewModel(
                viewModelStoreOwner = createReportEntry
            )

            LocationPickerScreen(
                viewModel = createReportViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onLocationConfirmed = { namaLokasi, lat, lng ->
                    createReportViewModel.setLocation(namaLokasi, lat, lng)
                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // DETAIL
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

            val detailViewModel: ReportDetailViewModel = viewModel(
                factory = ReportDetailViewModel.Factory(
                    reportRepository = reportRepository,
                    reportId = reportId
                )
            )

            ReportDetailScreen(
                viewModel = detailViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // ADMIN DASHBOARD (MAHASISWA 5)
        // ==================================

        composable(Routes.ADMIN_DASHBOARD) {

            val dashboardViewModel: AdminDashboardViewModel = viewModel(
                factory = AdminDashboardViewModel.Factory(
                    reportRepository
                )
            )

            AdminDashboardScreen(
                viewModel = dashboardViewModel,
                onNavigate = { route ->
                    if (route != Routes.ADMIN_DASHBOARD) {
                        navController.navigate(route) {
                            popUpTo(Routes.ADMIN_DASHBOARD) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onViewAllReports = {
                    navController.navigate(Routes.ADMIN_REPORTS) {
                        popUpTo(Routes.ADMIN_DASHBOARD) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onReportClick = { reportId ->
                    navController.navigate(Routes.adminReview(reportId))
                }
            )
        }

        // ==================================
        // ADMIN REPORTS (MAHASISWA 5)
        // ==================================

        composable(Routes.ADMIN_REPORTS) {

            val reportsViewModel: AdminReportsViewModel = viewModel(
                factory = AdminReportsViewModel.Factory(
                    reportRepository
                )
            )

            AdminReportsScreen(
                viewModel = reportsViewModel,
                onNavigate = { route ->
                    if (route != Routes.ADMIN_REPORTS) {
                        navController.navigate(route) {
                            popUpTo(Routes.ADMIN_DASHBOARD) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onReportClick = { reportId ->
                    navController.navigate(Routes.adminReview(reportId))
                }
            )
        }

        // ==================================
        // ADMIN REVIEW (MAHASISWA 5)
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

            val reviewViewModel: AdminReviewViewModel = viewModel(
                factory = AdminReviewViewModel.Factory(
                    reportRepository = reportRepository,
                    authRepository = authRepository,
                    userRepository = userRepository,
                    reportId = reportId
                )
            )

            AdminReviewScreen(
                viewModel = reviewViewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}