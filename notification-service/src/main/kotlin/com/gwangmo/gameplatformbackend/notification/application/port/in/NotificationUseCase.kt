package com.gwangmo.gameplatformbackend.notification.application.port.`in`

import com.gwangmo.gameplatformbackend.notification.domain.model.Notification

interface NotificationUseCase {
    fun getNotifications(query: GetNotificationsQuery): List<Notification>
    fun markAsRead(command: MarkAsReadCommand)
    fun countUnread(query: CountUnreadQuery): Long
}

data class GetNotificationsQuery(val userId: Long, val page: Int = 0, val size: Int = 20)
data class MarkAsReadCommand(val notificationId: Long, val userId: Long)
data class CountUnreadQuery(val userId: Long)