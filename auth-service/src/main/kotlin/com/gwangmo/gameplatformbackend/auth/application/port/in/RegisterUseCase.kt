package com.gwangmo.gameplatformbackend.auth.application.port.`in`

data class RegisterCommand(
    val email: String,
    val password: String,
)

data class RegisterResult(val userId: Long)

interface RegisterUseCase {
    fun register(command: RegisterCommand): RegisterResult
}