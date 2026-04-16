package com.gwangmo.gameplatformbackend.player.infrastructure.persistence.query

import com.gwangmo.gameplatformbackend.player.application.port.out.PlayerQueryRepository
import com.gwangmo.gameplatformbackend.player.application.query.PlayerDto
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.UserId
import com.gwangmo.gameplatformbackend.player.infrastructure.persistence.PlayerJpaEntity
import org.springframework.data.domain.PageRequest
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Component
import java.util.Optional

interface PlayerQueryJpa : JpaRepository<PlayerJpaEntity, Long> {
    fun findByUserId(userId: Long): Optional<PlayerJpaEntity>

    @Query("SELECT p FROM PlayerJpaEntity p ORDER BY p.level DESC, p.experience DESC")
    fun findAllOrderByLevelDesc(pageable: org.springframework.data.domain.Pageable): List<PlayerJpaEntity>
}

@Component
class PlayerQueryRepositoryAdapter(
    private val jpa: PlayerQueryJpa,
) : PlayerQueryRepository {

    override fun findById(id: PlayerId): PlayerDto? =
        jpa.findById(id.value).map { it.toDto() }.orElse(null)

    override fun findByUserId(userId: UserId): PlayerDto? =
        jpa.findByUserId(userId.value).map { it.toDto() }.orElse(null)

    override fun findAll(page: Int, size: Int): List<PlayerDto> =
        jpa.findAllOrderByLevelDesc(PageRequest.of(page, size)).map { it.toDto() }
}