package com.example.accountwebhook.filter

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.filter.OncePerRequestFilter


/**
 Webhook 요청에 대한 기본 헤더 검증필터
 webhooks 경로에 대해서만 동작
 필수 헤더(X-Signature, X-Event-Id) 존재 여부 검사
 */

class WebhookSignatureFilter : OncePerRequestFilter() {

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        return !request.requestURI.startsWith("/webhooks/")
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val signature = request.getHeader("X-Signature")
        val eventId = request.getHeader("X-Event-Id")

        if (signature.isNullOrBlank() || eventId.isNullOrBlank()) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Missing headers"
            )
            return
        }


        filterChain.doFilter(request, response)
    }
}
