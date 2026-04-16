package com.gwangmo.gameplatformbackend.auth.domain.service

import com.gwangmo.gameplatformbackend.auth.domain.model.Token
import com.gwangmo.gameplatformbackend.auth.domain.model.TokenType
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import java.time.Duration
import java.time.Instant

class TokenDomainService {

    fun createAccessToken(userId: UserId, tokenValue: String): Token = Token(
        value = tokenValue,
        userId = userId,
        type = TokenType.ACCESS,
        expiresAt = Instant.now().plus(ACCESS_TOKEN_TTL),
    )

    fun createRefreshToken(userId: UserId, tokenValue: String): Token = Token(
        value = tokenValue,
        userId = userId,
        type = TokenType.REFRESH,
        expiresAt = Instant.now().plus(REFRESH_TOKEN_TTL),
    )

    companion object {
        val ACCESS_TOKEN_TTL: Duration = Duration.ofHours(1)
        val REFRESH_TOKEN_TTL: Duration = Duration.ofDays(7)
    }
}
