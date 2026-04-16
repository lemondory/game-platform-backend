package com.gwangmo.gameplatformbackend.ranking.application.service

import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.GetPlayerRankQuery
import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.GetTopRankingQuery
import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.RankingUseCase
import com.gwangmo.gameplatformbackend.ranking.application.port.`in`.UpdateScoreCommand
import com.gwangmo.gameplatformbackend.ranking.application.port.out.RankingRepository
import com.gwangmo.gameplatformbackend.ranking.domain.model.LeaderBoard
import com.gwangmo.gameplatformbackend.ranking.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.ranking.domain.model.RankingEntry
import com.gwangmo.gameplatformbackend.ranking.domain.model.Score
import org.springframework.stereotype.Service

@Service
class RankingService(
    private val rankingRepository: RankingRepository,
) : RankingUseCase {

    override fun updateScore(command: UpdateScoreCommand) {
        rankingRepository.upsertScore(
            playerId = PlayerId(command.playerId),
            nickname = command.nickname,
            score = Score(command.score),
        )
    }

    override fun getTopRanking(query: GetTopRankingQuery): LeaderBoard {
        val entries = rankingRepository.findTopN(query.limit)
        val total = rankingRepository.countTotal()
        return LeaderBoard(entries = entries, totalPlayers = total)
    }

    override fun getPlayerRank(query: GetPlayerRankQuery): RankingEntry =
        rankingRepository.findRank(PlayerId(query.playerId))
            ?: error("랭킹 정보가 없습니다. playerId=${query.playerId}")
}