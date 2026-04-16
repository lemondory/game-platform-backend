package com.gwangmo.gameplatformbackend.auth.application.port.out

import com.gwangmo.gameplatformbackend.auth.domain.model.Token
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import java.time.Duration

interface TokenStore {
    fun save(token: Token)
    fun findByValue(tokenValue: String): Token?
    fun deleteByUserId(userId: UserId)
    fun isBlacklisted(tokenValue: String): Boolean
    fun blacklist(tokenValue: String, ttl: Duration)
}