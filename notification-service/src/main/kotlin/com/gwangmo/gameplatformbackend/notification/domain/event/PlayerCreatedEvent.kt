package com.gwangmo.gameplatformbackend.notification.domain.event

import java.time.Instant

/** player-service에서 발행, notification-service에서 수신하는 Kafka 이벤트 */
data class PlayerCreatedEvent(
    val userId: Long,
    val playerId: Long,
    val nickname: String,
    val occurredAt: Instant = Instant.now(),
)

data class RankingUpdatedEvent(
    val playerId: Long,
    val userId: Long,
    val nickname: String,
    val previousRank: Long?,
    val currentRank: Long,
    val occurredAt: Instant = Instant.now(),
)

data class PlayerLevelUpEvent(
    val playerId: Long,
    val userId: Long,
    val previousLevel: Int,
    val currentLevel: Int,
    val occurredAt: Instant = Instant.now(),
)