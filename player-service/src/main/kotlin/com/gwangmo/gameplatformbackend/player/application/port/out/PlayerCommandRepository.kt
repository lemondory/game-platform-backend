package com.gwangmo.gameplatformbackend.player.application.port.out

import com.gwangmo.gameplatformbackend.player.domain.model.Player
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.UserId

/** CQRS Write 전용 포트 — 상태 변경 작업만 담당 */
interface PlayerCommandRepository {
    fun save(player: Player): Player
    fun findById(id: PlayerId): Player?
    fun findByUserId(userId: UserId): Player?
    fun delete(id: PlayerId)
}
