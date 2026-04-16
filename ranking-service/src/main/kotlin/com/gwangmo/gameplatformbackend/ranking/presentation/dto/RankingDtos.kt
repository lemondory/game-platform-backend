package com.gwangmo.gameplatformbackend.ranking.presentation.dto

import com.gwangmo.gameplatformbackend.ranking.domain.model.LeaderBoard
import com.gwangmo.gameplatformbackend.ranking.domain.model.RankingEntry
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size

data class UpdateScoreRequest(
    @field:NotBlank
    @field:Size(min = 2, max = 20)
    val nickname: String,

    @field:Positive
    val score: Double,
)

data class RankingEntryResponse(
    val playerId: Long,
    val nickname: String,
    val score: Double,
    val rank: Long?,
) {
    companion object {
        fun from(entry: RankingEntry) = RankingEntryResponse(
            playerId = entry.playerId.value,
            nickname = entry.nickname,
            score = entry.score.value,
            rank = entry.rank?.value,
        )
    }
}

data class LeaderBoardResponse(
    val entries: List<RankingEntryResponse>,
    val totalPlayers: Long,
) {
    companion object {
        fun from(leaderBoard: LeaderBoard) = LeaderBoardResponse(
            entries = leaderBoard.entries.map { RankingEntryResponse.from(it) },
            totalPlayers = leaderBoard.totalPlayers,
        )
    }
}