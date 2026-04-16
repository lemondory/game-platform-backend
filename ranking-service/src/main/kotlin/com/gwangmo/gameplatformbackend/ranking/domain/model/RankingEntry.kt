package com.gwangmo.gameplatformbackend.ranking.domain.model

data class RankingEntry(
    val playerId: PlayerId,
    val nickname: String,
    val score: Score,
    val rank: Rank?,        // null = 아직 조회 전
)

@JvmInline value class PlayerId(val value: Long)
@JvmInline value class Score(val value: Double)
@JvmInline value class Rank(val value: Long)   // 1-based (1위, 2위, ...)