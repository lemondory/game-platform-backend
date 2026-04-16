package com.gwangmo.gameplatformbackend.player.application.query

import com.gwangmo.gameplatformbackend.player.application.port.`in`.GetPlayerByUserIdQuery
import com.gwangmo.gameplatformbackend.player.application.port.`in`.GetPlayerQuery
import com.gwangmo.gameplatformbackend.player.application.port.out.PlayerQueryRepository
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.UserId
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional(readOnly = true)
class GetPlayerQueryHandler(
    private val playerQueryRepository: PlayerQueryRepository,
) {
    fun handle(query: GetPlayerQuery): PlayerDto =
        playerQueryRepository.findById(PlayerId(query.playerId))
            ?: error("플레이어를 찾을 수 없습니다. playerId=${query.playerId}")

    fun handle(query: GetPlayerByUserIdQuery): PlayerDto =
        playerQueryRepository.findByUserId(UserId(query.userId))
            ?: error("플레이어를 찾을 수 없습니다. userId=${query.userId}")
}