package com.example.accountwebhook.config

import com.example.accountwebhook.util.HmacVerifier
import com.example.accountwebhook.filter.WebhookSignatureFilter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

/**
 * Webhook 전용 Security 설정
 *
 * Webhook 엔드포인트는 일반 사용자 인증(JWT / 세션 등)을 사용하지 않고,
 * HMAC 서명 검증을 통해 요청의 무결성과 신뢰성을 보장한다.
 *
 * 주요 역할:
 * - CSRF 비활성화 (서버 간 통신)
 * - Webhook 엔드포인트 접근 허용
 * - HMAC 서명 검증 필터 등록
 */
@Configuration
@EnableWebSecurity
class WebhookSecurityConfig(
    private val hmacVerifier: HmacVerifier
) {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests {
                it.requestMatchers("/webhooks/**").permitAll()
                it.anyRequest().permitAll()
            }
            .addFilterBefore(
                WebhookSignatureFilter(),
                UsernamePasswordAuthenticationFilter::class.java
            )

        return http.build()
    }
}
