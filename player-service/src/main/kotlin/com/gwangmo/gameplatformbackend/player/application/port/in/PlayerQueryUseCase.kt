package com.gwangmo.gameplatformbackend.player.application.port.`in`

import com.gwangmo.gameplatformbackend.player.application.query.PlayerDto

interface PlayerQueryUseCase {
    fun getPlayer(query: GetPlayerQuery): PlayerDto
    fun getPlayerByUserId(query: GetPlayerByUserIdQuery): PlayerDto
}

data class GetPlayerQuery(val playerId: Long)
data class GetPlayerByUserIdQuery(val userId: Long)
