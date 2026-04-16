package com.gwangmo.gameplatformbackend.auth.infrastructure.security

import com.gwangmo.gameplatformbackend.auth.domain.model.UserId
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class JwtTokenProvider(
    private val jwtEncoder: JwtEncoder,
    private val jwtDecoder: JwtDecoder,
    @Value("\${auth.jwt.access-token-expiry-ms:3600000}") private val accessExpiryMs: Long,
    @Value("\${auth.jwt.refresh-token-expiry-ms:604800000}") private val refreshExpiryMs: Long,
) {
    fun generateAccessToken(userId: UserId): String = encode(userId, accessExpiryMs)

    fun generateRefreshToken(userId: UserId): String = encode(userId, refreshExpiryMs)

    fun extractUserId(token: String): UserId =
        UserId(jwtDecoder.decode(token).subject!!.toLong())

    fun isValid(token: String): Boolean =
        runCatching { jwtDecoder.decode(token) }.isSuccess

    private fun encode(userId: UserId, expiryMs: Long): String {
        val now = Instant.now()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        val claims = JwtClaimsSet.builder()
            .subject(userId.value.toString())
            .issuedAt(now)
            .expiresAt(now.plusMillis(expiryMs))
            .build()
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue
    }
}
