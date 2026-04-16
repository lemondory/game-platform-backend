package com.gwangmo.gameplatformbackend.gateway.controller

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/fallback")
class FallbackController {

    @GetMapping("/auth")
    fun authFallback(): ResponseEntity<FallbackResponse> =
        fallback("auth-service")

    @GetMapping("/player")
    fun playerFallback(): ResponseEntity<FallbackResponse> =
        fallback("player-service")

    @GetMapping("/ranking")
    fun rankingFallback(): ResponseEntity<FallbackResponse> =
        fallback("ranking-service")

    @GetMapping("/notification")
    fun notificationFallback(): ResponseEntity<FallbackResponse> =
        fallback("notification-service")

    private fun fallback(service: String) =
        ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(FallbackResponse(service = service, message = "서비스가 일시적으로 사용할 수 없습니다. 잠시 후 다시 시도해주세요."))
}

data class FallbackResponse(val service: String, val message: String)