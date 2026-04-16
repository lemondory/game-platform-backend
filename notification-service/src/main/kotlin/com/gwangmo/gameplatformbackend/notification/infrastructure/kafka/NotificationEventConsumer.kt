package com.gwangmo.gameplatformbackend.notification.infrastructure.kafka

import com.gwangmo.gameplatformbackend.notification.application.service.NotificationService
import com.gwangmo.gameplatformbackend.notification.domain.event.PlayerCreatedEvent
import com.gwangmo.gameplatformbackend.notification.domain.event.PlayerLevelUpEvent
import com.gwangmo.gameplatformbackend.notification.domain.event.RankingUpdatedEvent
import com.gwangmo.gameplatformbackend.notification.domain.model.UserId
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class NotificationEventConsumer(
    private val notificationService: NotificationService,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @KafkaListener(topics = ["\${kafka.topics.player-created}"], groupId = "\${spring.kafka.consumer.group-id}")
    fun onPlayerCreated(event: PlayerCreatedEvent) {
        log.info("PlayerCreatedEvent 수신: userId=${event.userId}, nickname=${event.nickname}")
        notificationService.createWelcome(UserId(event.userId), event.nickname)
    }

    @KafkaListener(topics = ["\${kafka.topics.ranking-updated}"], groupId = "\${spring.kafka.consumer.group-id}")
    fun onRankingUpdated(event: RankingUpdatedEvent) {
        log.info("RankingUpdatedEvent 수신: userId=${event.userId}, rank=${event.currentRank}")
        notificationService.createRankingUpdated(
            userId = UserId(event.userId),
            previousRank = event.previousRank,
            currentRank = event.currentRank,
        )
    }

    @KafkaListener(topics = ["\${kafka.topics.player-level-up}"], groupId = "\${spring.kafka.consumer.group-id}")
    fun onPlayerLevelUp(event: PlayerLevelUpEvent) {
        log.info("PlayerLevelUpEvent 수신: userId=${event.userId}, ${event.previousLevel} → ${event.currentLevel}")
        notificationService.createLevelUp(
            userId = UserId(event.userId),
            previousLevel = event.previousLevel,
            currentLevel = event.currentLevel,
        )
    }
}