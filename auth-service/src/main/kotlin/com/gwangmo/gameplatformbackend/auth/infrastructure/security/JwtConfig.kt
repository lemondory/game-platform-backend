package com.gwangmo.gameplatformbackend.auth.infrastructure.security

import com.nimbusds.jose.jwk.OctetSequenceKey
import com.nimbusds.jose.jwk.JWKSet
import com.nimbusds.jose.jwk.source.ImmutableJWKSet
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.util.Base64
import javax.crypto.spec.SecretKeySpec

@Configuration
class JwtConfig {

    @Bean
    fun jwtEncoder(@Value("\${auth.jwt.secret}") secret: String): JwtEncoder {
        val secretBytes = Base64.getDecoder().decode(secret)
        val key = OctetSequenceKey.Builder(secretBytes).build()
        return NimbusJwtEncoder(ImmutableJWKSet(JWKSet(key)))
    }

    @Bean
    fun jwtDecoder(@Value("\${auth.jwt.secret}") secret: String): JwtDecoder {
        val secretBytes = Base64.getDecoder().decode(secret)
        val key = SecretKeySpec(secretBytes, "HmacSHA256")
        return NimbusJwtDecoder.withSecretKey(key).build()
    }
}
