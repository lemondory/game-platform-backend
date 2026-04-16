package com.gwangmo.gameplatformbackend.player.application.command

import com.gwangmo.gameplatformbackend.player.application.port.`in`.GainExperienceCommand
import com.gwangmo.gameplatformbackend.player.application.port.out.PlayerCommandRepository
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class GainExperienceCommandHandler(
    private val playerCommandRepository: PlayerCommandRepository,
) {
    fun handle(command: GainExperienceCommand) {
        val player = playerCommandRepository.findById(PlayerId(command.playerId))
            ?: error("플레이어를 찾을 수 없습니다. playerId=${command.playerId}")

        val updated = player.gainExperience(command.amount)
        playerCommandRepository.save(updated)
    }
}