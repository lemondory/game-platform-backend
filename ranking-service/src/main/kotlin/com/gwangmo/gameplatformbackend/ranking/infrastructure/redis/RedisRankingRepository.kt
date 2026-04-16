package com.gwangmo.gameplatformbackend.ranking.infrastructure.redis

import com.gwangmo.gameplatformbackend.ranking.application.port.out.RankingRepository
import com.gwangmo.gameplatformbackend.ranking.domain.model.PlayerId
import com.gwangmo.gameplatformbackend.ranking.domain.model.Rank
import com.gwangmo.gameplatformbackend.ranking.domain.model.RankingEntry
import com.gwangmo.gameplatformbackend.ranking.domain.model.Score
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component

/**
 * Redis Sorted Set 구조:
 *   Key   : "ranking:global"
 *   Member: "{playerId}:{nickname}"   ← 닉네임 변경 시 기존 member 삭제 후 재삽입 필요
 *   Score : 경험치(Double)
 */
@Component
class RedisRankingRepository(
    private val redisTemplate: StringRedisTemplate,
) : RankingRepository {

    private val ops get() = redisTemplate.opsForZSet()
    private val key = "ranking:global"

    override fun upsertScore(playerId: PlayerId, nickname: String, score: Score) {
        // 기존 member 제거 (닉네임이 바뀐 경우 대비)
        removeOldMember(playerId)
        ops.add(key, member(playerId, nickname), score.value)
    }

    override fun findRank(playerId: PlayerId): RankingEntry? {
        val member = findMember(playerId) ?: return null
        val score = ops.score(key, member) ?: return null
        // ZREVRANK: 내림차순 순위 (0-based)
        val zeroBasedRank = ops.reverseRank(key, member) ?: return null
        return RankingEntry(
            playerId = playerId,
            nickname = parseNickname(member),
            score = Score(score),
            rank = Rank(zeroBasedRank + 1),
        )
    }

    override fun findTopN(limit: Int): List<RankingEntry> {
        val membersWithScores = ops.reverseRangeWithScores(key, 0, limit.toLong() - 1)
            ?: return emptyList()

        return membersWithScores.mapIndexed { index, tuple ->
            val member = tuple.value ?: return@mapIndexed null
            val (playerId, nickname) = parseMember(member)
            RankingEntry(
                playerId = PlayerId(playerId),
                nickname = nickname,
                score = Score(tuple.score ?: 0.0),
                rank = Rank((index + 1).toLong()),
            )
        }.filterNotNull()
    }

    override fun countTotal(): Long = ops.size(key) ?: 0L

    // member 형식: "{playerId}:{nickname}"
    private fun member(playerId: PlayerId, nickname: String) = "${playerId.value}:$nickname"

    private fun parseNickname(member: String) = member.substringAfter(":")

    private fun parseMember(member: String): Pair<Long, String> {
        val colonIdx = member.indexOf(':')
        return member.substring(0, colonIdx).toLong() to member.substring(colonIdx + 1)
    }

    private fun findMember(playerId: PlayerId): String? {
        // ZSCAN으로 playerId prefix 검색 (소규모에서는 ZRANGE + filter도 가능)
        val cursor = ops.scan(key, org.springframework.data.redis.core.ScanOptions.scanOptions()
            .match("${playerId.value}:*").count(1).build())
        return cursor.use { if (it.hasNext()) it.next().value else null }
    }

    private fun removeOldMember(playerId: PlayerId) {
        val existing = findMember(playerId)
        if (existing != null) ops.remove(key, existing)
    }
}