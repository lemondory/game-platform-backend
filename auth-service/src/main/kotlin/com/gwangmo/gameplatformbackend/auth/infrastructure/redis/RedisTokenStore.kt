package com.gwangmo.gameplatformbackend.auth.infrastructure.redis

import com.gwangmo.gameplatformbackend.auth.application.port.out.TokenStore
import com.gwangmo.gameplatformbackend.auth.domain.model.Token
import com.gwangmo.gameplatformbackend.auth.domain.model.TokenType
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant
import java.util.concurrent.TimeUnit

@Component
class RedisTokenStore(
    private val redisTemplate: StringRedisTemplate,
) : TokenStore {

    override fun save(token: Token) {
        val ttl = Duration.between(Instant.now(), token.expiresAt)
        when (token.type) {
            TokenType.ACCESS -> Unit // JWT 자체 검증으로 충분 — Redis에 저장하지 않음
            TokenType.REFRESH -> {
                // value → userId 역방향 조회용
                redisTemplate.opsForValue().set(refreshValueKey(token.value), token.userId.value.toString(), ttl)
                // userId → 최신 refresh token (삭제용)
                redisTemplate.opsForValue().set(refreshUserKey(token.userId), token.value, ttl)
            }
        }
    }

    override fun findByValue(tokenValue: String): Token? {
        val userIdStr = redisTemplate.opsForValue().get(refreshValueKey(tokenValue)) ?: return null
        val remainingSeconds = redisTemplate.getExpire(refreshValueKey(tokenValue), TimeUnit.SECONDS)
        val expiresAt = if (remainingSeconds > 0) Instant.now().plusSeconds(remainingSeconds)
                        else return null // TTL 만료
        return Token(
            value = tokenValue,
            userId = UserId(userIdStr.toLong()),
            type = TokenType.REFRESH,
            expiresAt = expiresAt,
        )
    }

    override fun deleteByUserId(userId: UserId) {
        val tokenValue = redisTemplate.opsForValue().get(refreshUserKey(userId))
        if (tokenValue != null) {
            redisTemplate.delete(refreshValueKey(tokenValue))
        }
        redisTemplate.delete(refreshUserKey(userId))
    }

    override fun isBlacklisted(tokenValue: String): Boolean =
        redisTemplate.hasKey(blacklistKey(tokenValue))

    override fun blacklist(tokenValue: String, ttl: Duration) {
        redisTemplate.opsForValue().set(blacklistKey(tokenValue), "1", ttl)
    }

    private fun refreshValueKey(tokenValue: String) = "token:refresh:value:$tokenValue"
    private fun refreshUserKey(userId: UserId) = "token:refresh:user:${userId.value}"
    private fun blacklistKey(tokenValue: String) = "token:blacklist:$tokenValue"
}