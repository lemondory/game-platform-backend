package com.gwangmo.gameplatformbackend.player.domain.model

import com.gwangmo.gameplatformbackend.player.domain.event.PlayerCreatedEvent
import java.time.Instant

data class Player(
    val id: PlayerId,
    val userId: UserId,
    val nickname: Nickname,
    val level: Level,
    val experience: Experience,
    val createdAt: Instant,
) {
    fun gainExperience(amount: Int): Player {
        val newExperience = experience.plus(amount)
        val newLevel = Level.calculateFrom(newExperience)
        return copy(experience = newExperience, level = newLevel)
    }

    companion object {
        fun create(userId: UserId, nickname: Nickname): Pair<Player, PlayerCreatedEvent> {
            val player = Player(
                id = PlayerId(0),
                userId = userId,
                nickname = nickname,
                level = Level.initial(),
                experience = Experience(0),
                createdAt = Instant.now(),
            )
            return player to PlayerCreatedEvent(userId = userId, nickname = nickname)
        }
    }
}

@JvmInline value class PlayerId(val value: Long)
@JvmInline value class UserId(val value: Long)
@JvmInline value class Nickname(val value: String)

@JvmInline value class Level(val value: Int) {
    companion object {
        fun initial() = Level(1)
        fun calculateFrom(experience: Experience) = Level(experience.value / 1000 + 1)
    }
}

@JvmInline value class Experience(val value: Int) {
    fun plus(amount: Int) = Experience(value + amount)
}
