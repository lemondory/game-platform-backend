package com.gwangmo.gameplatformbackend.notification.infrastructure.persistence

import com.gwangmo.gameplatformbackend.notification.application.port.out.NotificationRepository
import com.gwangmo.gameplatformbackend.notification.domain.model.Notification
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationId
import com.gwangmo.gameplatformbackend.notification.domain.model.UserId
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.Optional

interface NotificationJpa : JpaRepository<NotificationJpaEntity, Long> {
    fun findByUserId(userId: Long, pageable: org.springframework.data.domain.Pageable): List<NotificationJpaEntity>
    fun countByUserIdAndIsRead(userId: Long, isRead: Boolean): Long
}

@Component
class NotificationRepositoryAdapter(
    private val jpa: NotificationJpa,
) : NotificationRepository {

    override fun save(notification: Notification): Notification =
        jpa.save(NotificationJpaEntity.fromDomain(notification)).toDomain()

    override fun findByUserId(userId: UserId, page: Int, size: Int): List<Notification> =
        jpa.findByUserId(
            userId.value,
            PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")),
        ).map { it.toDomain() }

    override fun findById(id: NotificationId): Notification? =
        jpa.findById(id.value).map { it.toDomain() }.orElse(null)

    override fun countUnreadByUserId(userId: UserId): Long =
        jpa.countByUserIdAndIsRead(userId.value, isRead = false)
}