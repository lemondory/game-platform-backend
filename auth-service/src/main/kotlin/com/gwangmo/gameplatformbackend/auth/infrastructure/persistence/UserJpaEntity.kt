package com.gwangmo.gameplatformbackend.auth.infrastructure.persistence

import com.gwangmo.gameplatformbackend.auth.domain.model.Email
import com.gwangmo.gameplatformbackend.auth.domain.model.User
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import com.gwangmo.gameplatformbackend.auth.domain.model.UserRole
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false)
    val email: String,

    @Column(nullable = false)
    val passwordHash: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val role: UserRole,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
) {
    fun toDomain(): User = User(
        id = UserId(id),
        email = Email(email),
        passwordHash = passwordHash,
        role = role,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(user: User) = UserJpaEntity(
            id = user.id.value,
            email = user.email.value,
            passwordHash = user.passwordHash,
            role = user.role,
            createdAt = user.createdAt,
        )
    }
}
