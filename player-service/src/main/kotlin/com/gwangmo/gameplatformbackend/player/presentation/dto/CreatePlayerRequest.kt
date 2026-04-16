package com.gwangmo.gameplatformbackend.player.presentation.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class CreatePlayerRequest(
    @field:Positive
    val userId: Long,

    @field:NotBlank
    @field:Size(min = 2, max = 20)
    val nickname: String,
)