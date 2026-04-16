package com.gwangmo.gameplatformbackend.notification.application.service

import com.gwangmo.gameplatformbackend.notification.application.port.`in`.CountUnreadQuery
import com.gwangmo.gameplatformbackend.notification.application.port.`in`.GetNotificationsQuery
import com.gwangmo.gameplatformbackend.notification.application.port.`in`.MarkAsReadCommand
import com.gwangmo.gameplatformbackend.notification.application.port.`in`.NotificationUseCase
import com.gwangmo.gameplatformbackend.notification.application.port.out.NotificationRepository
import com.gwangmo.gameplatformbackend.notification.domain.model.Notification
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationId
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationType
import com.gwangmo.gameplatformbackend.notification.domain.model.UserId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class NotificationService(
    private val notificationRepository: NotificationRepository,
) : NotificationUseCase {

    fun createWelcome(userId: UserId, nickname: String) {
        val notification = Notification(
            id = NotificationId(0),
            userId = userId,
            type = NotificationType.WELCOME,
            message = "환영합니다, ${nickname}님! 게임을 즐겨보세요.",
            isRead = false,
            createdAt = Instant.now(),
        )
        notificationRepository.save(notification)
    }

    fun createRankingUpdated(userId: UserId, previousRank: Long?, currentRank: Long) {
        val message = if (previousRank != null)
            "${previousRank}위에서 ${currentRank}위로 변동되었습니다."
        else
            "랭킹 ${currentRank}위에 등록되었습니다."

        notificationRepository.save(
            Notification(
                id = NotificationId(0),
                userId = userId,
                type = NotificationType.RANKING_UPDATED,
                message = message,
                isRead = false,
                createdAt = Instant.now(),
            )
        )
    }

    fun createLevelUp(userId: UserId, previousLevel: Int, currentLevel: Int) {
        notificationRepository.save(
            Notification(
                id = NotificationId(0),
                userId = userId,
                type = NotificationType.LEVEL_UP,
                message = "레벨 ${previousLevel}에서 ${currentLevel}로 레벨업했습니다!",
                isRead = false,
                createdAt = Instant.now(),
            )
        )
    }

    @Transactional(readOnly = true)
    override fun getNotifications(query: GetNotificationsQuery): List<Notification> =
        notificationRepository.findByUserId(UserId(query.userId), query.page, query.size)

    override fun markAsRead(command: MarkAsReadCommand) {
        val notification = notificationRepository.findById(NotificationId(command.notificationId))
            ?: error("알림을 찾을 수 없습니다. id=${command.notificationId}")
        require(notification.userId.value == command.userId) { "권한이 없습니다." }
        notificationRepository.save(notification.markAsRead())
    }

    @Transactional(readOnly = true)
    override fun countUnread(query: CountUnreadQuery): Long =
        notificationRepository.countUnreadByUserId(UserId(query.userId))
}