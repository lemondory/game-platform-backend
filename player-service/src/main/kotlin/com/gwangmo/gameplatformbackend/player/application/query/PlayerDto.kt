package com.gwangmo.gameplatformbackend.player.application.query

data class PlayerDto(
    val id: Long,
    val userId: Long,
    val nickname: String,
    val level: Int,
    val experience: Int,
)
