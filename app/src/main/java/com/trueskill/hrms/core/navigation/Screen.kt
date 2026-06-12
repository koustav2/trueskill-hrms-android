package com.trueskill.hrms.core.navigation

import android.net.Uri

/** Type-safe route definitions for the app. */
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object RegisterSuccess : Screen("register_success")
    data object VerifyOtp : Screen("verify_otp/{email}") {
        // URL-encode so the '@' and '.' in an email can't break route matching.
        fun routeFor(email: String) = "verify_otp/${Uri.encode(email)}"
        const val ARG = "email"
    }
    data object ForgotPassword : Screen("forgot_password")
    data object ResetPassword : Screen("reset_password")

    data object Dashboard : Screen("dashboard")
    data object Profile : Screen("profile")
    data object ChangePassword : Screen("change_password")
    data object Leave : Screen("leave")
    data object Documents : Screen("documents")
    data object OnboardingDocuments : Screen("onboarding_documents")
    data object PendingApproval : Screen("pending_approval")
    data object Attendance : Screen("attendance")
    data object SalarySlip : Screen("salary_slip")
    data object Tasks : Screen("tasks")
    data object Tour : Screen("tour")
    data object Advance : Screen("advance")
    data object Notices : Screen("notices")

    // Admin (HR_ADMIN)
    data object AdminDashboard : Screen("admin_dashboard")
    data object AdminEmployees : Screen("admin_employees")
    data object AdminEmployeeDetail : Screen("admin_employee/{employeeId}") {
        fun routeFor(id: String) = "admin_employee/$id"
        const val ARG = "employeeId"
    }
    data object AdminAttendance : Screen("admin_attendance/{userId}?name={name}") {
        fun routeFor(userId: String, name: String) = "admin_attendance/$userId?name=${Uri.encode(name)}"
        const val ARG_USER = "userId"
        const val ARG_NAME = "name"
    }
    data object AdminLeaves : Screen("admin_leaves")
    data object AdminTours : Screen("admin_tours")
    data object AdminAdvances : Screen("admin_advances")
    data object AdminSalary : Screen("admin_salary")
    data object AdminPostNotice : Screen("admin_post_notice")

    companion object {
        const val GRAPH_AUTH = "graph_auth"
        const val GRAPH_MAIN = "graph_main"
        const val GRAPH_ADMIN = "graph_admin"
    }
}
