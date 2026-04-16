package com.gwangmo.gameplatformbackend.auth.domain.model

import java.time.Instant

data class User(
    val id: UserId,
    val email: Email,
    val passwordHash: String,
    val role: UserRole,
    val createdAt: Instant,
)

@JvmInline value class UserId(val value: Long)
@JvmInline value class Email(val value: String)

enum class UserRole { PLAYER, ADMIN }
