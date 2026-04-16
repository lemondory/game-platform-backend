package com.gwangmo.gameplatformbackend.notification.presentation.controller

import com.gwangmo.gameplatformbackend.notification.application.port.`in`.CountUnreadQuery
import com.gwangmo.gameplatformbackend.notification.application.port.`in`.GetNotificationsQuery
import com.gwangmo.gameplatformbackend.notification.application.port.`in`.MarkAsReadCommand
import com.gwangmo.gameplatformbackend.notification.application.port.`in`.NotificationUseCase
import com.gwangmo.gameplatformbackend.notification.presentation.dto.NotificationResponse
import com.gwangmo.gameplatformbackend.notification.presentation.dto.UnreadCountResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(
    private val notificationUseCase: NotificationUseCase,
) {
    @GetMapping
    fun getNotifications(
        @RequestParam userId: Long,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ResponseEntity<List<NotificationResponse>> {
        val notifications = notificationUseCase.getNotifications(
            GetNotificationsQuery(userId = userId, page = page, size = size)
        )
        return ResponseEntity.ok(notifications.map { NotificationResponse.from(it) })
    }

    @GetMapping("/unread-count")
    fun countUnread(@RequestParam userId: Long): ResponseEntity<UnreadCountResponse> {
        val count = notificationUseCase.countUnread(CountUnreadQuery(userId))
        return ResponseEntity.ok(UnreadCountResponse(count))
    }

    @PatchMapping("/{notificationId}/read")
    fun markAsRead(
        @PathVariable notificationId: Long,
        @RequestParam userId: Long,
    ): ResponseEntity<Void> {
        notificationUseCase.markAsRead(MarkAsReadCommand(notificationId, userId))
        return ResponseEntity.noContent().build()
    }
}