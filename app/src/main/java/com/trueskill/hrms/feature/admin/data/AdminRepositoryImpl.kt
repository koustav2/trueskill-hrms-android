package com.trueskill.hrms.feature.admin.data

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.admin.domain.AdminAdvance
import com.trueskill.hrms.feature.admin.domain.AdminAttendance
import com.trueskill.hrms.feature.admin.domain.AdminDocument
import com.trueskill.hrms.feature.admin.domain.AdminLeave
import com.trueskill.hrms.feature.admin.domain.AdminRepository
import com.trueskill.hrms.feature.admin.domain.AdminSummary
import com.trueskill.hrms.feature.admin.domain.AdminTour
import com.trueskill.hrms.feature.admin.domain.Employee
import com.trueskill.hrms.feature.admin.domain.EmployeeDetail
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val api: AdminApi,
) : AdminRepository {

    override suspend fun summary(): Resource<AdminSummary> =
        when (val r = safeApiCall { api.summary() }) {
            is Resource.Success -> Resource.Success(AdminSummary(r.data.pendingDocuments, r.data.pendingLeaves, r.data.activeEmployees))
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun employees(status: String?): Resource<List<Employee>> =
        when (val r = safeApiCall { api.employees(status) }) {
            is Resource.Success -> Resource.Success(r.data.map { it.toDomain() })
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun employee(id: String): Resource<EmployeeDetail> =
        when (val r = safeApiCall { api.employee(id) }) {
            is Resource.Success -> Resource.Success(
                EmployeeDetail(
                    employee = r.data.employee.toDomain(),
                    documents = r.data.documents.map { AdminDocument(it.id, it.type, it.fileUrl, it.fileUrlBack, it.number, it.status, it.remarks) },
                )
            )
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun pendingLeaves(): Resource<List<AdminLeave>> =
        when (val r = safeApiCall { api.leaves("APPLIED") }) {
            is Resource.Success -> Resource.Success(r.data.map {
                AdminLeave(it.id, it.type, it.startDate, it.endDate, it.days, it.remarks, it.status, it.employeeName, it.employeeCode)
            })
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun pendingTours(): Resource<List<AdminTour>> =
        when (val r = safeApiCall { api.tours("APPLIED") }) {
            is Resource.Success -> Resource.Success(r.data.map {
                AdminTour(it.id, it.place, it.fromDate, it.toDate, it.purpose, it.status, it.employeeName, it.employeeCode)
            })
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun pendingAdvances(status: String): Resource<List<AdminAdvance>> =
        when (val r = safeApiCall { api.advances(status) }) {
            is Resource.Success -> Resource.Success(r.data.map {
                AdminAdvance(it.id, it.amount, it.reason, it.status, it.employeeName, it.employeeCode)
            })
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun attendance(date: String?, userId: String?): Resource<List<AdminAttendance>> =
        when (val r = safeApiCall { api.attendance(date, userId) }) {
            is Resource.Success -> Resource.Success(r.data.map {
                AdminAttendance(
                    it.id, it.date, it.employeeName, it.employeeCode, it.status,
                    it.checkIn, it.checkOut, it.selfieUrl, it.checkInAddress, it.checkOutAddress,
                )
            })
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun verifyDocument(id: String, status: String, remarks: String?): Resource<Unit> =
        unitOf(safeApiCall { api.verifyDocument(id, DecisionRequest(status, remarks)) })

    override suspend fun setEmployeeStatus(id: String, action: String): Resource<Unit> =
        unitOf(safeApiCall { api.setEmployeeStatus(id, StatusRequest(action)) })

    override suspend fun decideLeave(id: String, status: String, remarks: String?): Resource<Unit> =
        unitOf(safeApiCall { api.decideLeave(id, DecisionRequest(status, remarks)) })

    override suspend fun decideTour(id: String, status: String, remarks: String?): Resource<Unit> =
        unitOf(safeApiCall { api.decideTour(id, DecisionRequest(status, remarks)) })

    override suspend fun decideAdvance(id: String, status: String, remarks: String?): Resource<Unit> =
        unitOf(safeApiCall { api.decideAdvance(id, DecisionRequest(status, remarks)) })

    override suspend fun postNotice(title: String, body: String): Resource<Unit> =
        unitOf(safeApiCall { api.postNotice(NoticeRequest(title, body)) })

    override suspend fun createSalary(userId: String, month: Int, year: Int, gross: Double, deductions: Double): Resource<Unit> =
        unitOf(safeApiCall { api.createSalary(CreateSalaryRequest(userId, month, year, gross, deductions)) })

    private fun <T> unitOf(res: Resource<T>): Resource<Unit> = when (res) {
        is Resource.Success -> Resource.Success(Unit)
        is Resource.Error -> res
        Resource.Loading -> Resource.Loading
    }
}

private fun EmployeeDto.toDomain() = Employee(id, employeeCode, email, status, fullName, department, designation)
