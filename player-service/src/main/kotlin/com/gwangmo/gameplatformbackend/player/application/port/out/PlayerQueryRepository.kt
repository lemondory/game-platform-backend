package com.gwangmo.gameplatformbackend.player.application.port.out

import com.gwangmo.gameplatformbackend.player.application.query.PlayerDto
import com.gwangmo.gameplatformbackend.player.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.player.domain.model.UserId

/** CQRS Read 전용 포트 — 조회 최적화 쿼리 담당 (읽기 모델 분리 가능) */
interface PlayerQueryRepository {
    fun findById(id: PlayerId): PlayerDto?
    fun findByUserId(userId: UserId): PlayerDto?
    fun findAll(page: Int, size: Int): List<PlayerDto>
}
