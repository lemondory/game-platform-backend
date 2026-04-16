package com.gwangmo.gameplatformbackend.auth.application.port.`in`

data class LogoutCommand(val accessToken: String)

interface LogoutUseCase {
    fun logout(command: LogoutCommand)
}