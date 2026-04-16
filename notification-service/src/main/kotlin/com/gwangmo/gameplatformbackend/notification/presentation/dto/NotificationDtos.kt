package com.gwangmo.gameplatformbackend.notification.presentation.dto

import com.gwangmo.gameplatformbackend.notification.domain.model.Notification
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationType
import java.time.Instant

data class NotificationResponse(
    val id: Long,
    val type: NotificationType,
    val message: String,
    val isRead: Boolean,
    val createdAt: Instant,
) {
    companion object {
        fun from(n: Notification) = NotificationResponse(
            id = n.id.value,
            type = n.type,
            message = n.message,
            isRead = n.isRead,
            createdAt = n.createdAt,
        )
    }
}

data class UnreadCountResponse(val count: Long)