package com.trueskill.hrms.feature.attendance.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class Attendance(
    val date: String,
    val checkIn: String?,
    val checkOut: String?,
    val totalMinutes: Int?,
    val status: String?,
    val checkInAddress: String? = null,
    val checkOutAddress: String? = null,
)

interface AttendanceRepository {
    suspend fun today(): Resource<Attendance>
    suspend fun checkIn(selfieUri: String, lat: Double?, lng: Double?, address: String?): Resource<Attendance>
    suspend fun checkOut(lat: Double?, lng: Double?, address: String?): Resource<Attendance>
    suspend fun history(month: Int?, year: Int?): Resource<List<Attendance>>
}

class GetTodayAttendanceUseCase @Inject constructor(private val repo: AttendanceRepository) {
    suspend operator fun invoke() = repo.today()
}
class CheckInUseCase @Inject constructor(private val repo: AttendanceRepository) {
    suspend operator fun invoke(selfieUri: String, lat: Double?, lng: Double?, address: String?) =
        repo.checkIn(selfieUri, lat, lng, address)
}
class CheckOutUseCase @Inject constructor(private val repo: AttendanceRepository) {
    suspend operator fun invoke(lat: Double?, lng: Double?, address: String?) = repo.checkOut(lat, lng, address)
}
class GetAttendanceHistoryUseCase @Inject constructor(private val repo: AttendanceRepository) {
    suspend operator fun invoke(month: Int?, year: Int?): Resource<List<Attendance>> = repo.history(month, year)
}
