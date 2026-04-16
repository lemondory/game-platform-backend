package com.gwangmo.gameplatformbackend.notification.domain.model

import java.time.Instant

data class Notification(
    val id: NotificationId,
    val userId: UserId,
    val type: NotificationType,
    val message: String,
    val isRead: Boolean,
    val createdAt: Instant,
) {
    fun markAsRead(): Notification = copy(isRead = true)
}

@JvmInline value class NotificationId(val value: Long)
@JvmInline value class UserId(val value: Long)

enum class NotificationType {
    WELCOME,            // 회원가입 환영
    RANKING_UPDATED,    // 순위 변동
    LEVEL_UP,           // 레벨업
}