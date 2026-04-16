package com.gwangmo.gameplatformbackend.ranking.presentation.controller

import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.GetPlayerRankQuery
import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.GetTopRankingQuery
import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.RankingUseCase
import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.UpdateScoreCommand
import com.gwangmo.gameplatformbackend.ranking.presentation.dto.LeaderBoardResponse
import com.gwangmo.gameplatformbackend.ranking.presentation.dto.RankingEntryResponse
import com.gwangmo.gameplatformbackend.ranking.presentation.dto.UpdateScoreRequest
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/rankings")
class RankingController(
    private val rankingUseCase: RankingUseCase,
) {
    /** 점수 등록/갱신 — player-service 이벤트 수신 후 내부 호출 또는 직접 API */
    @PutMapping("/{playerId}/score")
    fun updateScore(
        @PathVariable playerId: Long,
        @Valid @RequestBody request: UpdateScoreRequest,
    ): ResponseEntity<Void> {
        rankingUseCase.updateScore(
            UpdateScoreCommand(playerId = playerId, nickname = request.nickname, score = request.score)
        )
        return ResponseEntity.noContent().build()
    }

    /** 상위 N명 리더보드 */
    @GetMapping("/top")
    fun getTopRanking(
        @RequestParam(defaultValue = "100") limit: Int,
    ): ResponseEntity<LeaderBoardResponse> {
        val leaderBoard = rankingUseCase.getTopRanking(GetTopRankingQuery(limit = limit.coerceIn(1, 500)))
        return ResponseEntity.ok(LeaderBoardResponse.from(leaderBoard))
    }

    /** 특정 플레이어 순위 조회 */
    @GetMapping("/{playerId}/rank")
    fun getPlayerRank(@PathVariable playerId: Long): ResponseEntity<RankingEntryResponse> {
        val entry = rankingUseCase.getPlayerRank(GetPlayerRankQuery(playerId))
        return ResponseEntity.ok(RankingEntryResponse.from(entry))
    }
}