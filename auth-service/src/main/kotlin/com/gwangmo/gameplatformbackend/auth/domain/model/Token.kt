package com.gwangmo.gameplatformbackend.auth.domain.model

import java.time.Instant

data class Token(
    val value: String,
    val userId: UserId,
    val type: TokenType,
    val expiresAt: Instant,
) {
    fun isExpired(): Boolean = Instant.now().isAfter(expiresAt)
}

enum class TokenType { ACCESS, REFRESH }
