package com.trueskill.hrms.feature.notices.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class Notice(val id: String, val title: String, val body: String, val createdAt: String?)
data class AppNotification(val id: String, val title: String, val body: String?, val read: Boolean, val createdAt: String?)

interface NoticesRepository {
    suspend fun notices(): Resource<List<Notice>>
    suspend fun notifications(): Resource<List<AppNotification>>
    suspend fun markRead(id: String): Resource<Unit>
}

class GetNoticesUseCase @Inject constructor(private val repo: NoticesRepository) {
    suspend operator fun invoke() = repo.notices()
}
class GetNotificationsUseCase @Inject constructor(private val repo: NoticesRepository) {
    suspend operator fun invoke() = repo.notifications()
}
class MarkNotificationReadUseCase @Inject constructor(private val repo: NoticesRepository) {
    suspend operator fun invoke(id: String) = repo.markRead(id)
}
