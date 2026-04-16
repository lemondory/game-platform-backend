package com.gwangmo.gameplatformbackend.player.application.port.`in`

import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId

interface PlayerCommandUseCase {
    fun createPlayer(command: CreatePlayerCommand): PlayerId
    fun gainExperience(command: GainExperienceCommand)
}

data class CreatePlayerCommand(
    val userId: Long,
    val nickname: String,
)

data class GainExperienceCommand(
    val playerId: Long,
    val amount: Int,
)
