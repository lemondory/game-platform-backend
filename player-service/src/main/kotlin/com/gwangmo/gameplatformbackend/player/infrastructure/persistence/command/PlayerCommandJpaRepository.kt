package com.gwangmo.gameplatformbackend.player.infrastructure.persistence.command

import com.gwangmo.gameplatformbackend.player.application.port.out.PlayerCommandRepository
import com.gwangmo.gameplatformbackend.player.domain.model.Player
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.UserId
import com.gwangmo.gameplatformbackend.player.infrastructure.persistence.PlayerJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Component
import java.util.Optional

interface PlayerCommandJpa : JpaRepository<PlayerJpaEntity, Long> {
    fun findByUserId(userId: Long): Optional<PlayerJpaEntity>
}

@Component
class PlayerCommandRepositoryAdapter(
    private val jpa: PlayerCommandJpa,
) : PlayerCommandRepository {

    override fun save(player: Player): Player =
        jpa.save(PlayerJpaEntity.fromDomain(player)).toDomain()

    override fun findById(id: PlayerId): Player? =
        jpa.findById(id.value).map { it.toDomain() }.orElse(null)

    override fun findByUserId(userId: UserId): Player? =
        jpa.findByUserId(userId.value).map { it.toDomain() }.orElse(null)

    override fun delete(id: PlayerId) =
        jpa.deleteById(id.value)
}
