package com.trueskill.hrms.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.trueskill.hrms.feature.admin.presentation.AdminAdvancesScreen
import com.trueskill.hrms.feature.admin.presentation.AdminAttendanceScreen
import com.trueskill.hrms.feature.admin.presentation.AdminDashboardScreen
import com.trueskill.hrms.feature.admin.presentation.AdminEmployeeDetailScreen
import com.trueskill.hrms.feature.admin.presentation.AdminEmployeesScreen
import com.trueskill.hrms.feature.admin.presentation.AdminLeavesScreen
import com.trueskill.hrms.feature.admin.presentation.AdminPostNoticeScreen
import com.trueskill.hrms.feature.admin.presentation.AdminSalaryScreen
import com.trueskill.hrms.feature.admin.presentation.AdminToursScreen
import com.trueskill.hrms.feature.auth.presentation.changepassword.ChangePasswordScreen
import com.trueskill.hrms.feature.auth.presentation.forgot.ForgotPasswordScreen
import com.trueskill.hrms.feature.auth.presentation.login.LoginScreen
import com.trueskill.hrms.feature.auth.presentation.register.RegisterScreen
import com.trueskill.hrms.feature.auth.presentation.reset.ResetPasswordScreen
import com.trueskill.hrms.feature.auth.presentation.verify.VerifyOtpScreen
import com.trueskill.hrms.feature.advance.presentation.AdvanceScreen
import com.trueskill.hrms.feature.attendance.presentation.AttendanceScreen
import com.trueskill.hrms.feature.dashboard.presentation.DashboardScreen
import com.trueskill.hrms.feature.documents.presentation.DocumentsScreen
import com.trueskill.hrms.feature.leave.presentation.LeaveScreen
import com.trueskill.hrms.feature.notices.presentation.NoticesScreen
import com.trueskill.hrms.feature.onboarding.presentation.PendingApprovalScreen
import com.trueskill.hrms.feature.profile.presentation.ProfileScreen
import com.trueskill.hrms.feature.salary.presentation.SalaryScreen
import com.trueskill.hrms.feature.tasks.presentation.TasksScreen
import com.trueskill.hrms.feature.tour.presentation.TourScreen

@Composable
fun AppNavGraph(startState: StartState) {
    val navController = rememberNavController()
    // Capture the start graph ONCE. If we recomputed it on every startState change
    // (e.g. auto-login flipping isLoggedIn), the NavHost would rebuild and reset to
    // the new graph's start destination — yanking the user off the onboarding flow.
    val startGraph = remember {
        when (startState) {
            StartState.ADMIN -> Screen.GRAPH_ADMIN
            StartState.EMPLOYEE -> Screen.GRAPH_MAIN
            StartState.ONBOARDING -> Screen.OnboardingDocuments.route
            StartState.PENDING_APPROVAL -> Screen.PendingApproval.route
            else -> Screen.GRAPH_AUTH
        }
    }

    NavHost(navController = navController, startDestination = startGraph) {

        // ── Auth graph ──────────────────────────────────
        navigation(startDestination = Screen.Login.route, route = Screen.GRAPH_AUTH) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoggedIn = { isAdmin, status ->
                        // Gate the dashboard on activation: an employee can only enter
                        // the main app once HR has verified all documents (status ACTIVE).
                        val target = when {
                            isAdmin -> Screen.GRAPH_ADMIN
                            status == "ACTIVE" -> Screen.GRAPH_MAIN
                            status == "DOCS_PENDING" || status == "PENDING_VERIFY" -> Screen.OnboardingDocuments.route
                            else -> Screen.PendingApproval.route
                        }
                        navController.navigate(target) {
                            popUpTo(Screen.GRAPH_AUTH) { inclusive = true }
                        }
                    },
                    onRegister = { navController.navigate(Screen.Register.route) },
                    onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) },
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    // OTP verification disabled for now: register auto-logs in, then
                    // goes straight to mandatory document upload.
                    onRegistered = {
                        navController.navigate(Screen.OnboardingDocuments.route) {
                            popUpTo(Screen.Login.route) { inclusive = false }
                        }
                    },
                )
            }
            composable(
                route = Screen.VerifyOtp.route,
                arguments = listOf(navArgument(Screen.VerifyOtp.ARG) { type = NavType.StringType }),
            ) {
                VerifyOtpScreen(onVerified = {
                    // Auto-logged-in after verify → mandatory document upload (stays in this
                    // graph so it shows directly, no jump to the dashboard).
                    navController.navigate(Screen.OnboardingDocuments.route) {
                        popUpTo(Screen.Login.route) { inclusive = false }
                    }
                })
            }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onHaveCode = { navController.navigate(Screen.ResetPassword.route) },
                )
            }
            composable(Screen.ResetPassword.route) {
                ResetPasswordScreen(
                    onBack = { navController.popBackStack() },
                    onDone = { navController.popBackStack(Screen.Login.route, inclusive = false) },
                )
            }
        }

        // ── Onboarding gate (top-level so they can be start destinations) ──
        // Mandatory document upload. Submitting moves the account to DOCS_SUBMITTED
        // on the server; the user then waits for HR verification — NOT the dashboard.
        composable(Screen.OnboardingDocuments.route) {
            DocumentsScreen(
                onBack = {},
                mandatory = true,
                onSubmitted = {
                    navController.navigate(Screen.PendingApproval.route) {
                        popUpTo(Screen.OnboardingDocuments.route) { inclusive = true }
                    }
                },
            )
        }
        // Waiting screen: dashboard stays locked until HR verifies all documents
        // (status becomes ACTIVE), at which point the user is forwarded to it.
        composable(Screen.PendingApproval.route) {
            PendingApprovalScreen(
                onApproved = {
                    navController.navigate(Screen.GRAPH_MAIN) {
                        popUpTo(Screen.PendingApproval.route) { inclusive = true }
                    }
                },
                onLoggedOut = {
                    navController.navigate(Screen.GRAPH_AUTH) {
                        popUpTo(Screen.PendingApproval.route) { inclusive = true }
                    }
                },
                onReupload = { navController.navigate(Screen.OnboardingDocuments.route) },
            )
        }

        // ── Main graph ──────────────────────────────────
        navigation(startDestination = Screen.Dashboard.route, route = Screen.GRAPH_MAIN) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigate = { navController.navigate(it.route) },
                    onLogout = {
                        navController.navigate(Screen.GRAPH_AUTH) {
                            popUpTo(Screen.GRAPH_MAIN) { inclusive = true }
                        }
                    },
                )
            }
            composable(Screen.Profile.route) { ProfileScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.ChangePassword.route) { ChangePasswordScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Leave.route) { LeaveScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Documents.route) { DocumentsScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Attendance.route) { AttendanceScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.SalarySlip.route) { SalaryScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Tasks.route) { TasksScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Tour.route) { TourScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Advance.route) { AdvanceScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.Notices.route) { NoticesScreen(onBack = { navController.popBackStack() }) }
        }

        // ── Admin graph (HR_ADMIN) ──────────────────────
        navigation(startDestination = Screen.AdminDashboard.route, route = Screen.GRAPH_ADMIN) {
            composable(Screen.AdminDashboard.route) {
                AdminDashboardScreen(
                    onNavigate = { navController.navigate(it.route) },
                    onLogout = {
                        navController.navigate(Screen.GRAPH_AUTH) {
                            popUpTo(Screen.GRAPH_ADMIN) { inclusive = true }
                        }
                    },
                )
            }
            composable(Screen.AdminEmployees.route) {
                AdminEmployeesScreen(
                    onBack = { navController.popBackStack() },
                    onOpenEmployee = { id -> navController.navigate(Screen.AdminEmployeeDetail.routeFor(id)) },
                    onOpenAttendance = { id, name -> navController.navigate(Screen.AdminAttendance.routeFor(id, name)) },
                )
            }
            composable(
                route = Screen.AdminEmployeeDetail.route,
                arguments = listOf(navArgument(Screen.AdminEmployeeDetail.ARG) { type = NavType.StringType }),
            ) {
                AdminEmployeeDetailScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.AdminAttendance.route,
                arguments = listOf(
                    navArgument(Screen.AdminAttendance.ARG_USER) { type = NavType.StringType },
                    navArgument(Screen.AdminAttendance.ARG_NAME) { type = NavType.StringType; defaultValue = "" },
                ),
            ) { AdminAttendanceScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.AdminLeaves.route) { AdminLeavesScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.AdminTours.route) { AdminToursScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.AdminAdvances.route) { AdminAdvancesScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.AdminSalary.route) { AdminSalaryScreen(onBack = { navController.popBackStack() }) }
            composable(Screen.AdminPostNotice.route) { AdminPostNoticeScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
