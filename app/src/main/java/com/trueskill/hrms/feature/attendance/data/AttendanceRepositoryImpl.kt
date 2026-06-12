package com.trueskill.hrms.feature.attendance.data

import android.content.Context
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.core.network.toMultipart
import com.trueskill.hrms.feature.attendance.domain.Attendance
import com.trueskill.hrms.feature.attendance.domain.AttendanceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepositoryImpl @Inject constructor(
    private val api: AttendanceApi,
    @ApplicationContext private val context: Context,
) : AttendanceRepository {

    override suspend fun today() = map(safeApiCall { api.today() })

    override suspend fun checkIn(selfieUri: String, lat: Double?, lng: Double?, address: String?): Resource<Attendance> {
        val part = context.toMultipart(selfieUri, "selfie")
            ?: return Resource.Error("Could not read the selfie image")
        val textType = "text/plain".toMediaTypeOrNull()
        val latPart = lat?.toString()?.toRequestBody(textType)
        val lngPart = lng?.toString()?.toRequestBody(textType)
        val addressPart = address?.toRequestBody(textType)
        return map(safeApiCall { api.checkIn(part, latPart, lngPart, addressPart) })
    }

    override suspend fun checkOut(lat: Double?, lng: Double?, address: String?) =
        map(safeApiCall { api.checkOut(CheckOutBody(lat, lng, address)) })

    override suspend fun history(month: Int?, year: Int?): Resource<List<Attendance>> =
        when (val res = safeApiCall { api.history(month, year) }) {
            is Resource.Success -> Resource.Success(res.data.map { it.toDomain() })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    private fun map(res: Resource<AttendanceDto>): Resource<Attendance> = when (res) {
        is Resource.Success -> Resource.Success(res.data.toDomain())
        is Resource.Error -> res
        Resource.Loading -> Resource.Loading
    }
}

private fun AttendanceDto.toDomain() =
    Attendance(date, checkIn, checkOut, totalMinutes, status, checkInAddress, checkOutAddress)
