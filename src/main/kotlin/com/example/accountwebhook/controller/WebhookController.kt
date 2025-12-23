package com.example.accountwebhook.controller

import com.example.accountwebhook.application.WebhookReceiveService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController

/**
 * Webhook 수신 컨트롤러
 *
 * 외부 시스템에서 전달되는 계정 변경 Webhook 요청을
 * HTTP 레벨에서 수신하는 역할을 담당한다.
 *
 * 컨트롤러의 책임:
 * - HTTP 요청/응답 처리
 * - 헤더 및 바디 값 추출
 * - 실제 비즈니스 로직은 WebhookReceiveService 에 위임
 *
 * 특징:
 * - 컨트롤러는 최대한 얇게 유지
 * - 검증 / 중복 처리 / 비동기 처리는 서비스 계층에서 수행
 */
@RestController
class WebhookController(
    private val receiveService: WebhookReceiveService
) {

    /**
     * 계정 변경 Webhook 수신
     *
     * @param signature
     *  - X-Signature 헤더 값
     *  - payload 에 대한 HMAC-SHA256 서명
     *
     * @param eventId
     *  - X-Event-Id 헤더 값
     *  - 이벤트의 고유 식별자 (idempotency 기준)
     *
     * @param body
     *  - Webhook 요청 본문(JSON 문자열)
     *
     * @return ResponseEntity<String>
     *  - Webhook 수신 처리 결과 메시지
     */
    @PostMapping("/webhooks/account-changes")
    fun receive(
        @RequestHeader("X-Signature") signature: String,
        @RequestHeader("X-Event-Id") eventId: String,
        @RequestBody body: String
    ): ResponseEntity<String> {

        return receiveService.receive(
            eventId = eventId,
            signature = signature,
            payload = body
        )
    }
}
