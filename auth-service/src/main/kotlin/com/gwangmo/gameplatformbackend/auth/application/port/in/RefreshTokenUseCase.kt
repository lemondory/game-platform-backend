package com.gwangmo.gameplatformbackend.auth.application.port.`in`

data class RefreshCommand(val refreshToken: String)

interface RefreshTokenUseCase {
    fun refresh(command: RefreshCommand): TokenPair
}