package com.gwangmo.gameplatformbackend.gateway.filter

import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.core.Ordered
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

/**
 * Gateway 전역 JWT 검증 필터.
 * 공개 경로는 통과, 나머지는 JWT 유효성 검증 후 X-User-Id 헤더를 추가하여 하위 서비스로 전달.
 */
@Component
class JwtAuthenticationFilter(
    private val jwtDecoder: JwtDecoder,
) : GlobalFilter, Ordered {

    private val publicPaths = setOf(
        "/api/v1/auth/login",
        "/api/v1/auth/register",
    )

    override fun getOrder(): Int = -100 // 최우선 실행

    override fun filter(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void> {
        val path = exchange.request.path.value()
        if (publicPaths.any { path.startsWith(it) }) {
            return chain.filter(exchange)
        }

        val token = extractBearerToken(exchange) ?: return unauthorized(exchange)

        return try {
            val jwt = jwtDecoder.decode(token)
            val userId = jwt.subject ?: return unauthorized(exchange)

            // 검증된 userId를 하위 서비스로 전달 (서비스에서 Security 재검증 없이 신뢰)
            val mutatedRequest = exchange.request.mutate()
                .header("X-User-Id", userId)
                .build()
            chain.filter(exchange.mutate().request(mutatedRequest).build())
        } catch (e: Exception) {
            unauthorized(exchange)
        }
    }

    private fun extractBearerToken(exchange: ServerWebExchange): String? {
        val header = exchange.request.headers.getFirst(HttpHeaders.AUTHORIZATION) ?: return null
        return if (header.startsWith("Bearer ")) header.removePrefix("Bearer ") else null
    }

    private fun unauthorized(exchange: ServerWebExchange): Mono<Void> {
        exchange.response.statusCode = HttpStatus.UNAUTHORIZED
        return exchange.response.setComplete()
    }
}