package com.gwangmo.gameplatformbackend.auth.application.service

import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LoginCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LoginUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LogoutCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.LogoutUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RefreshCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RefreshTokenUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RegisterCommand
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RegisterResult
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.RegisterUseCase
import com.gwangmo.gameplatformbackend.auth.application.port.`in`.TokenPair
import com.gwangmo.gameplatformbackend.auth.application.port.out.TokenStore
import com.gwangmo.gameplatformbackend.auth.application.port.out.UserRepository
import com.gwangmo.gameplatformbackend.auth.domain.model.Email
import com.gwangmo.gameplatformbackend.auth.domain.model.User
import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import com.gwangmo.gameplatformbackend.auth.domain.model.UserRole
import com.gwangmo.gameplatformbackend.auth.domain.service.TokenDomainService
import com.gwangmo.gameplatformbackend.auth.infrastructure.security.JwtTokenProvider
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant

@Service
@Transactional
class AuthApplicationService(
    private val userRepository: UserRepository,
    private val tokenStore: TokenStore,
    private val tokenDomainService: TokenDomainService,
    private val jwtTokenProvider: JwtTokenProvider,
    private val passwordEncoder: PasswordEncoder,
) : LoginUseCase, LogoutUseCase, RegisterUseCase, RefreshTokenUseCase {

    override fun register(command: RegisterCommand): RegisterResult {
        require(!userRepository.existsByEmail(Email(command.email))) {
            "이미 사용 중인 이메일입니다."
        }
        val user = User(
            id = UserId(0),
            email = Email(command.email),
            passwordHash = passwordEncoder.encode(command.password),
            role = UserRole.PLAYER,
            createdAt = Instant.now(),
        )
        val saved = userRepository.save(user)
        return RegisterResult(userId = saved.id.value)
    }

    override fun login(command: LoginCommand): TokenPair {
        val user = userRepository.findByEmail(Email(command.email))
            ?: throw IllegalArgumentException("이메일 또는 비밀번호가 올바르지 않습니다.")

        require(passwordEncoder.matches(command.password, user.passwordHash)) {
            "이메일 또는 비밀번호가 올바르지 않습니다."
        }

        return issueTokenPair(user.id)
    }

    override fun logout(command: LogoutCommand) {
        val remainingTtl = runCatching {
            jwtTokenProvider.extractUserId(command.accessToken).let {
                tokenStore.deleteByUserId(it)
            }
            // 남은 유효 시간만큼 블랙리스트 유지 (최대 1시간)
            TokenDomainService.ACCESS_TOKEN_TTL
        }.getOrDefault(Duration.ofHours(1))

        tokenStore.blacklist(command.accessToken, remainingTtl)
    }

    override fun refresh(command: RefreshCommand): TokenPair {
        require(jwtTokenProvider.isValid(command.refreshToken)) {
            "유효하지 않은 리프레시 토큰입니다."
        }
        val storedToken = tokenStore.findByValue(command.refreshToken)
            ?: throw IllegalArgumentException("만료되었거나 이미 사용된 리프레시 토큰입니다.")

        // 기존 토큰 폐기 후 새 토큰 발급 (Refresh Token Rotation)
        tokenStore.deleteByUserId(storedToken.userId)
        return issueTokenPair(storedToken.userId)
    }

    private fun issueTokenPair(userId: UserId): TokenPair {
        val accessTokenValue = jwtTokenProvider.generateAccessToken(userId)
        val refreshTokenValue = jwtTokenProvider.generateRefreshToken(userId)

        tokenStore.save(tokenDomainService.createAccessToken(userId, accessTokenValue))
        tokenStore.save(tokenDomainService.createRefreshToken(userId, refreshTokenValue))

        return TokenPair(accessToken = accessTokenValue, refreshToken = refreshTokenValue)
    }
}