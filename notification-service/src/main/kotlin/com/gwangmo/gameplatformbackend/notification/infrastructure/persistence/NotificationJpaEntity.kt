package com.gwangmo.gameplatformbackend.notification.infrastructure.persistence

import com.gwangmo.gameplatformbackend.notification.domain.model.Notification
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationId
import com.gwangmo.gameplatformbackend.notification.domain.model.NotificationType
import com.gwangmo.gameplatformbackend.notification.domain.model.UserId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "notifications")
class NotificationJpaEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(nullable = false)
    val userId: Long,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val type: NotificationType,

    @Column(nullable = false, length = 500)
    val message: String,

    @Column(nullable = false)
    var isRead: Boolean = false,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
) {
    fun toDomain() = Notification(
        id = NotificationId(id),
        userId = UserId(userId),
        type = type,
        message = message,
        isRead = isRead,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(n: Notification) = NotificationJpaEntity(
            id = n.id.value,
            userId = n.userId.value,
            type = n.type,
            message = n.message,
            isRead = n.isRead,
            createdAt = n.createdAt,
        )
    }
}