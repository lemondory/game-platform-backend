package com.gwangmo.gameplatformbackend.player.infrastructure.persistence

import com.gwangmo.gameplatformbackend.player.application.query.PlayerDto
import com.gwangmo.gameplatformbackend.player.domain.model.Experience
import com.gwangmo.gameplatformbackend.player.domain.model.Level
import com.gwangmo.gameplatformbackend.player.domain.model.Nickname
import com.gwangmo.gameplatformbackend.player.domain.model.Player
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.UserId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "players")
class PlayerJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false)
    val userId: Long,

    @Column(unique = true, nullable = false)
    val nickname: String,

    @Column(nullable = false)
    val level: Int,

    @Column(nullable = false)
    val experience: Int,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
) {
    fun toDomain(): Player = Player(
        id = PlayerId(id),
        userId = UserId(userId),
        nickname = Nickname(nickname),
        level = Level(level),
        experience = Experience(experience),
        createdAt = createdAt,
    )

    fun toDto(): PlayerDto = PlayerDto(
        id = id,
        userId = userId,
        nickname = nickname,
        level = level,
        experience = experience,
    )

    companion object {
        fun fromDomain(player: Player) = PlayerJpaEntity(
            id = player.id.value,
            userId = player.userId.value,
            nickname = player.nickname.value,
            level = player.level.value,
            experience = player.experience.value,
            createdAt = player.createdAt,
        )
    }
}
