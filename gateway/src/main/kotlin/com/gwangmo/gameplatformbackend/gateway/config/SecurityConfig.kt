package com.gwangmo.gameplatformbackend.gateway.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.web.server.SecurityWebFilterChain
import java.util.Base64
import javax.crypto.spec.SecretKeySpec

@Configuration
@EnableWebFluxSecurity
class SecurityConfig {

    @Bean
    fun jwtDecoder(@Value("\${auth.jwt.secret}") secret: String): JwtDecoder {
        val key = SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256")
        return NimbusJwtDecoder.withSecretKey(key).build()
    }

    @Bean
    fun securityFilterChain(http: ServerHttpSecurity): SecurityWebFilterChain =
        http
            .csrf { it.disable() }
            // 실제 인증은 JwtAuthenticationFilter(GlobalFilter)가 담당
            // Spring Security는 permitAll로 통과시킨 뒤 GlobalFilter에서 처리
            .authorizeExchange { it.anyExchange().permitAll() }
            .build()
}