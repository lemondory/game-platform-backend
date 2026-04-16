package com.gwangmo.gameplatformbackend.player.domain.event

import com.gwangmo.gameplatformbackend.player.domain.model.Nickname
import com.gwangmo.gameplatformbackend.player.domain.model.UserId
import java.time.Instant

data class PlayerCreatedEvent(
    val userId: UserId,
    val nickname: Nickname,
    val occurredAt: Instant = Instant.now(),
)
