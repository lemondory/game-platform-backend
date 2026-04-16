package com.gwangmo.gameplatformbackend.ranking.application.port.out

import com.gwangmo.gameplatformbackend.ranking.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.ranking.domain.model.RankingEntry
import com.gwangmo.gameplatformbackend.ranking.domain.model.Score

/** Redis Sorted Set 연산을 추상화한 포트 */
interface RankingRepository {
    /** ZADD — 점수 등록 또는 갱신 */
    fun upsertScore(playerId: PlayerId, nickname: String, score: Score)

    /** ZREVRANK — 내림차순 순위 조회 (0-based → 반환 시 1-based 변환) */
    fun findRank(playerId: PlayerId): RankingEntry?

    /** ZREVRANGE WITHSCORES — 상위 N명 조회 */
    fun findTopN(limit: Int): List<RankingEntry>

    /** ZCARD — 전체 플레이어 수 */
    fun countTotal(): Long
}