package com.gwangmo.gameplatformbackend.auth.infrastructure.security

import com.gwangmo.gameplatformbackend.auth.application.port.out.TokenStore
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtTokenProvider: JwtTokenProvider,
    private val tokenStore: TokenStore,
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val token = extractBearerToken(request)

        if (token != null && !tokenStore.isBlacklisted(token) && jwtTokenProvider.isValid(token)) {
            val userId = jwtTokenProvider.extractUserId(token)
            val auth = UsernamePasswordAuthenticationToken(
                userId.value,
                null,
                listOf(SimpleGrantedAuthority("ROLE_PLAYER")),
            )
            SecurityContextHolder.getContext().authentication = auth
        }

        filterChain.doFilter(request, response)
    }

    private fun extractBearerToken(request: HttpServletRequest): String? {
        val header = request.getHeader("Authorization") ?: return null
        return if (header.startsWith("Bearer ")) header.removePrefix("Bearer ") else null
    }
}
