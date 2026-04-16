package com.gwangmo.gameplatformbackend.player.application.command

import com.gwangmo.gameplatformbackend.player.application.port.`in`.CreatePlayerCommand
import com.gwangmo.gameplatformbackend.player.application.port.out.PlayerCommandRepository
import com.gwangmo.gameplatformbackend.player.domain.model.Nickname
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.Player
import com.gwangmo.gameplatformbackend.player.domain.model.UserId
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
@Transactional
class CreatePlayerCommandHandler(
    private val playerCommandRepository: PlayerCommandRepository,
) {
    fun handle(command: CreatePlayerCommand): PlayerId {
        val userId = UserId(command.userId)

        require(playerCommandRepository.findByUserId(userId) == null) {
            "이미 생성된 플레이어가 있습니다. userId=${command.userId}"
        }

        val (player, _event) = Player.create(
            userId = userId,
            nickname = Nickname(command.nickname),
        )

        // TODO: _event를 ApplicationEventPublisher로 발행 (Saga 연동)

        return playerCommandRepository.save(player).id
    }
}