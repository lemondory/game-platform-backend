package com.gwangmo.gameplatformbackend.player.presentation.dto

import com.gwangmo.gameplatformbackend.player.application.query.PlayerDto

data class PlayerResponse(
    val id: Long,
    val nickname: String,
    val level: Int,
    val experience: Int,
) {
    companion object {
        fun from(dto: PlayerDto) = PlayerResponse(
            id = dto.id,
            nickname = dto.nickname,
            level = dto.level,
            experience = dto.experience,
        )
    }
}