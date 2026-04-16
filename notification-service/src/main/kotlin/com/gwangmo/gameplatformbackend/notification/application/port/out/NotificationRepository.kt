package com.gwangmo.gameplatformbackend.notification.application.port.out

import com.gwangmo.gameplatformbackend.notification.domain.model.Notification
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationId
import com.gwangmo.gameplatformbackend.notification.domain.model.UserId

interface NotificationRepository {
    fun save(notification: Notification): Notification
    fun findByUserId(userId: UserId, page: Int, size: Int): List<Notification>
    fun findById(id: NotificationId): Notification?
    fun countUnreadByUserId(userId: UserId): Long
}