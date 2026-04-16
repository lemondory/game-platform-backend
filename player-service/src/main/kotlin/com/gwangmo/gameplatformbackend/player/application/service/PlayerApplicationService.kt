package com.gwangmo.gameplatformbackend.player.application.service

import com.gwangmo.gameplatformbackend.player.application.command.CreatePlayerCommandHandler
import com.gwangmo.gameplatformbackend.player.application.command.GainExperienceCommandHandler
import com.gwangmo.gameplatformbackend.player.application.port.`in`.CreatePlayerCommand
import com.gwangmo.gameplatformbackend.player.application.port.`in`.GainExperienceCommand
import com.gwangmo.gameplatformbackend.player.application.port.`in`.GetPlayerByUserIdQuery
import com.gwangmo.gameplatformbackend.player.application.port.`in`.GetPlayerQuery
import com.gwangmo.gameplatformbackend.player.application.port.`in`.PlayerCommandUseCase
import com.gwangmo.gameplatformbackend.player.application.port.`in`.PlayerQueryUseCase
import com.gwangmo.gameplatformbackend.player.application.query.GetPlayerQueryHandler
import com.gwangmo.gameplatformbackend.player.application.query.PlayerDto
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import org.springframework.stereotype.Service

/**
 * CQRS 파사드 — Presentation 레이어는 이 서비스만 바라봄.
 * 내부적으로 Command/Query Handler에 위임.
 */
@Service
class PlayerApplicationService(
    private val createPlayerCommandHandler: CreatePlayerCommandHandler,
    private val gainExperienceCommandHandler: GainExperienceCommandHandler,
    private val getPlayerQueryHandler: GetPlayerQueryHandler,
) : PlayerCommandUseCase, PlayerQueryUseCase {

    override fun createPlayer(command: CreatePlayerCommand): PlayerId =
        createPlayerCommandHandler.handle(command)

    override fun gainExperience(command: GainExperienceCommand) =
        gainExperienceCommandHandler.handle(command)

    override fun getPlayer(query: GetPlayerQuery): PlayerDto =
        getPlayerQueryHandler.handle(query)

    override fun getPlayerByUserId(query: GetPlayerByUserIdQuery): PlayerDto =
        getPlayerQueryHandler.handle(query)
}
