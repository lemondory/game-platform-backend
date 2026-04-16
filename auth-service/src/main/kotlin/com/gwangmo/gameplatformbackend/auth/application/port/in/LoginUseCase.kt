package com.gwangmo.gameplatformbackend.auth.application.port.`in`

data class LoginCommand(
    val email: String,
    val password: String,
)

data class TokenPair(
    val accessToken: String,
    val refreshToken: String,
)

interface LoginUseCase {
    fun login(command: LoginCommand): TokenPair
}