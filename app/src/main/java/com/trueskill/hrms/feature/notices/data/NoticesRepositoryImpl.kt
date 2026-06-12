package com.trueskill.hrms.feature.notices.data

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.notices.domain.AppNotification
import com.trueskill.hrms.feature.notices.domain.Notice
import com.trueskill.hrms.feature.notices.domain.NoticesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoticesRepositoryImpl @Inject constructor(
    private val api: NoticesApi,
) : NoticesRepository {

    override suspend fun notices(): Resource<List<Notice>> =
        when (val res = safeApiCall { api.notices() }) {
            is Resource.Success -> Resource.Success(res.data.map { Notice(it.id, it.title, it.body, it.createdAt) })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun notifications(): Resource<List<AppNotification>> =
        when (val res = safeApiCall { api.notifications() }) {
            is Resource.Success -> Resource.Success(res.data.map { AppNotification(it.id, it.title, it.body, it.read, it.createdAt) })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun markRead(id: String): Resource<Unit> =
        when (val res = safeApiCall { api.markRead(id) }) {
            is Resource.Success -> Resource.Success(Unit)
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
}
