package com.gwangmo.gameplatformbackend.player.presentation.controller

import com.gwangmo.gameplatformbackend.player.application.port.`in`.CreatePlayerCommand
import com.gwangmo.gameplatformbackend.player.application.port.`in`.GetPlayerQuery
import com.gwangmo.gameplatformbackend.player.application.port.`in`.PlayerCommandUseCase
import com.gwangmo.gameplatformbackend.player.application.port.`in`.PlayerQueryUseCase
import com.gwangmo.gameplatformbackend.player.presentation.dto.CreatePlayerRequest
import com.gwangmo.gameplatformbackend.player.presentation.dto.PlayerResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.net.URI

@RestController
@RequestMapping("/api/v1/players")
class PlayerController(
    private val playerCommandUseCase: PlayerCommandUseCase,
    private val playerQueryUseCase: PlayerQueryUseCase,
) {
    @PostMapping
    fun createPlayer(@Valid @RequestBody request: CreatePlayerRequest): ResponseEntity<Void> {
        val playerId = playerCommandUseCase.createPlayer(
            CreatePlayerCommand(userId = request.userId, nickname = request.nickname)
        )
        return ResponseEntity.created(URI.create("/api/v1/players/${playerId.value}")).build()
    }

    @GetMapping("/{playerId}")
    fun getPlayer(@PathVariable playerId: Long): ResponseEntity<PlayerResponse> {
        val dto = playerQueryUseCase.getPlayer(GetPlayerQuery(playerId))
        return ResponseEntity.ok(PlayerResponse.from(dto))
    }
}