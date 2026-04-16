package com.gwangmo.gameplatformbackend.auth.presentation.controller

import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LoginCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LoginUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LogoutCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LogoutUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RefreshCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RefreshTokenUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RegisterCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RegisterUseCase
import com.gwangmo.gameplatformbackend.auth.presentation.dto.LoginRequest
import com.gwangmo.gameplatformbackend.auth.presentation.dto.LoginResponse
import com.gwangmo.gameplatformbackend.auth.presentation.dto.RegisterRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val loginUseCase: LoginUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val registerUseCase: RegisterUseCase,
    private val refreshTokenUseCase: RefreshTokenUseCase,
) {
    @PostMapping("/register")
    fun register(@Valid @RequestBody request: RegisterRequest): ResponseEntity<Void> {
        val result = registerUseCase.register(
            RegisterCommand(email = request.email, password = request.password)
        )
        return ResponseEntity.created(URI.create("/api/v1/players/${result.userId}")).build()
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<LoginResponse> {
        val tokenPair = loginUseCase.login(
            LoginCommand(email = request.email, password = request.password)
        )
        return ResponseEntity.ok(
            LoginResponse(accessToken = tokenPair.accessToken, refreshToken = tokenPair.refreshToken)
        )
    }

    @PostMapping("/refresh")
    fun refresh(
        @RequestHeader("Authorization") authorization: String,
    ): ResponseEntity<LoginResponse> {
        val refreshToken = authorization.removePrefix("Bearer ")
        val tokenPair = refreshTokenUseCase.refresh(RefreshCommand(refreshToken))
        return ResponseEntity.ok(
            LoginResponse(accessToken = tokenPair.accessToken, refreshToken = tokenPair.refreshToken)
        )
    }

    @PostMapping("/logout")
    fun logout(
        @RequestHeader("Authorization") authorization: String,
    ): ResponseEntity<Void> {
        val token = authorization.removePrefix("Bearer ")
        logoutUseCase.logout(LogoutCommand(accessToken = token))
        return ResponseEntity.noContent().build()
    }
}