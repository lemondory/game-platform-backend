package com.gwangmo.gameplatformbackend.auth.application.port.out

import com.gwangmo.gameplatformbackend.auth.domain.model.Email
import com.gwangmo.gameplatformbackend.auth.domain.model.User
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId

interface UserRepository {
    fun findByEmail(email: Email): User?
    fun findById(id: UserId): User?
    fun save(user: User): User
    fun existsByEmail(email: Email): Boolean
}