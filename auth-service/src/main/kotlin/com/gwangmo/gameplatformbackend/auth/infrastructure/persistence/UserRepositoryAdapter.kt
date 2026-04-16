package com.gwangmo.gameplatformbackend.auth.infrastructure.persistence

import com.gwangmo.gameplatformbackend.auth.application.port.out.UserRepository
import com.gwangmo.gameplatformbackend.auth.domain.model.Email
import com.gwangmo.gameplatformbackend.auth.domain.model.User
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import org.springframework.stereotype.Component

@Component
class UserRepositoryAdapter(
    private val jpaRepository: UserJpaRepository,
) : UserRepository {

    override fun findByEmail(email: Email): User? =
        jpaRepository.findByEmail(email.value).map { it.toDomain() }.orElse(null)

    override fun findById(id: UserId): User? =
        jpaRepository.findById(id.value).map { it.toDomain() }.orElse(null)

    override fun save(user: User): User =
        jpaRepository.save(UserJpaEntity.fromDomain(user)).toDomain()

    override fun existsByEmail(email: Email): Boolean =
        jpaRepository.existsByEmail(email.value)
}