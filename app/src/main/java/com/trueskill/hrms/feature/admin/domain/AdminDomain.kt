package com.trueskill.hrms.feature.admin.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class AdminSummary(val pendingDocuments: Int, val pendingLeaves: Int, val activeEmployees: Int)
data class Employee(
    val id: String,
    val employeeCode: String?,
    val email: String,
    val status: String,
    val fullName: String?,
    val department: String?,
    val designation: String?,
)
data class AdminDocument(
    val id: String,
    val type: String,
    val fileUrl: String?,
    val fileUrlBack: String?,
    val number: String?,
    val status: String,
    val remarks: String?,
)
data class EmployeeDetail(val employee: Employee, val documents: List<AdminDocument>)
data class AdminLeave(
    val id: String,
    val type: String,
    val startDate: String,
    val endDate: String,
    val days: Int?,
    val remarks: String?,
    val status: String,
    val employeeName: String,
    val employeeCode: String?,
)

data class AdminTour(
    val id: String,
    val place: String,
    val fromDate: String,
    val toDate: String,
    val purpose: String?,
    val status: String,
    val employeeName: String,
    val employeeCode: String?,
)
data class AdminAdvance(
    val id: String,
    val amount: Double,
    val reason: String?,
    val status: String,
    val employeeName: String,
    val employeeCode: String?,
)

data class AdminAttendance(
    val id: String,
    val date: String,
    val employeeName: String,
    val employeeCode: String?,
    val status: String?,
    val checkIn: String?,
    val checkOut: String?,
    val selfieUrl: String?,
    val checkInAddress: String?,
    val checkOutAddress: String?,
)

interface AdminRepository {
    suspend fun summary(): Resource<AdminSummary>
    suspend fun employees(status: String?): Resource<List<Employee>>
    suspend fun employee(id: String): Resource<EmployeeDetail>
    suspend fun setEmployeeStatus(id: String, action: String): Resource<Unit>
    suspend fun pendingLeaves(): Resource<List<AdminLeave>>
    suspend fun pendingTours(): Resource<List<AdminTour>>
    suspend fun pendingAdvances(status: String): Resource<List<AdminAdvance>>
    suspend fun attendance(date: String?, userId: String?): Resource<List<AdminAttendance>>
    suspend fun verifyDocument(id: String, status: String, remarks: String?): Resource<Unit>
    suspend fun decideLeave(id: String, status: String, remarks: String?): Resource<Unit>
    suspend fun decideTour(id: String, status: String, remarks: String?): Resource<Unit>
    suspend fun decideAdvance(id: String, status: String, remarks: String?): Resource<Unit>
    suspend fun postNotice(title: String, body: String): Resource<Unit>
    suspend fun createSalary(userId: String, month: Int, year: Int, gross: Double, deductions: Double): Resource<Unit>
}

class GetAdminSummaryUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke() = repo.summary()
}
class GetEmployeesUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(status: String? = null) = repo.employees(status)
}
class GetEmployeeDetailUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(id: String) = repo.employee(id)
}
class GetPendingLeavesUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke() = repo.pendingLeaves()
}
class VerifyDocumentUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(id: String, status: String, remarks: String? = null) = repo.verifyDocument(id, status, remarks)
}
class SetEmployeeStatusUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(id: String, action: String) = repo.setEmployeeStatus(id, action)
}
class DecideLeaveUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(id: String, status: String, remarks: String? = null) = repo.decideLeave(id, status, remarks)
}
class PostNoticeUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(title: String, body: String): Resource<Unit> {
        if (title.isBlank() || body.isBlank()) return Resource.Error("Title and body are required")
        return repo.postNotice(title, body)
    }
}
class GetPendingToursUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke() = repo.pendingTours()
}
class GetPendingAdvancesUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(status: String = "APPLIED") = repo.pendingAdvances(status)
}
class GetAdminAttendanceUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(date: String? = null, userId: String? = null) = repo.attendance(date, userId)
}
class DecideTourUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(id: String, status: String) = repo.decideTour(id, status, null)
}
class DecideAdvanceUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(id: String, status: String) = repo.decideAdvance(id, status, null)
}
class IssueSalaryUseCase @Inject constructor(private val repo: AdminRepository) {
    suspend operator fun invoke(userId: String, month: Int, year: Int, gross: Double, deductions: Double): Resource<Unit> {
        if (userId.isBlank()) return Resource.Error("Select an employee")
        if (month !in 1..12) return Resource.Error("Month must be 1-12")
        if (year < 2000) return Resource.Error("Enter a valid year")
        if (gross <= 0) return Resource.Error("Enter a valid gross amount")
        return repo.createSalary(userId, month, year, gross, deductions)
    }
}
