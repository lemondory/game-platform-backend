package com.gwangmo.gameplatformbackend.ranking.application.port.`in`

import com.gwangmo.gameplatformbackend.ranking.domain.model.LeaderBoard
import com.gwangmo.gameplatformbackend.ranking.domain.model.RankingEntry

interface RankingUseCase {
    fun updateScore(command: UpdateScoreCommand)
    fun getTopRanking(query: GetTopRankingQuery): LeaderBoard
    fun getPlayerRank(query: GetPlayerRankQuery): RankingEntry
}

data class UpdateScoreCommand(
    val playerId: Long,
    val nickname: String,
    val score: Double,
)

data class GetTopRankingQuery(val limit: Int = 100)

data class GetPlayerRankQuery(val playerId: Long)