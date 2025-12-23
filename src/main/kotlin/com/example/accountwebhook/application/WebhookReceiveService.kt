package com.example.accountwebhook.application

import com.example.accountwebhook.domain.event.EventStatus
import com.example.accountwebhook.domain.event.InboxEvent
import com.example.accountwebhook.infrastructure.repository.InboxEventRepository
import com.example.accountwebhook.util.EventPayloadParser
import com.example.accountwebhook.util.HmacVerifier
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Service

/**
 * Webhook 수신 서비스
 *
 * 외부 시스템에서 전달되는 Webhook 요청을 검증하고,
 * 이벤트를 안전하게 저장한 뒤 비동기 처리로 위임한다.
 *
 * 책임:
 * 1. HMAC 서명 검증
 * 2. 이벤트 중복 여부 확인 (idempotent 처리)
 * 3. 이벤트 저장 (InboxEvent)
 * 4. 비동기 처리 트리거
 *
 * 특징:
 * - HTTP 계층(Controller)과 비즈니스 로직을 분리
 * - 중복 요청 / 재전송에 대해 동일한 결과를 반환
 * - 실제 처리 로직은 비동기로 분리하여 응답 지연 방지
 */
@Service
class WebhookReceiveService(
    private val verifier: HmacVerifier,
    private val inboxRepo: InboxEventRepository,
    private val processor: EventProcessService,
    private val eventPayloadParser: EventPayloadParser
) {

    /**
     * Webhook 수신 처리
     *
     * @param eventId
     *  - 외부 시스템에서 전달되는 이벤트의 고유 식별자
     *
     * @param signature
     *  - 요청 헤더에 포함된 HMAC 서명 값
     *
     * @param payload
     *  - Webhook 요청 본문(JSON 문자열)
     *
     * 처리 흐름:
     * 1. HMAC 서명 검증 실패 시 401 반환
     * 2. 이미 수신된 이벤트가 존재할 경우 상태에 따라 응답
     * 3. 신규 이벤트일 경우 InboxEvent로 저장
     * 4. 이벤트 비동기 처리 실행
     *
     * @return ResponseEntity<String>
     *  - Webhook 수신 결과 메시지
     */
    fun receive(eventId: String, signature: String, payload: String): ResponseEntity<String> {

        // 1. HMAC 서명 검증
        if (!verifier.verify(payload, signature)) {
            return ResponseEntity.status(401).build()
        }

        // 2. 이벤트 중복 여부 확인 (idempotent 처리)
        val existing = inboxRepo.findByEventId(eventId)
        if (existing != null) {
            return when (existing.status) {
                EventStatus.DONE -> ResponseEntity.ok("이미 처리됨")
                EventStatus.PROCESSING -> ResponseEntity.ok("처리 중")
                EventStatus.FAILED -> ResponseEntity.status(409).body("이전 처리 실패")
                else -> ResponseEntity.ok("이미 수신됨")
            }
        }

        // 3. 신규 이벤트 저장
        val event = inboxRepo.save(
            InboxEvent(
                eventId = eventId,
                eventType = eventPayloadParser.extractType(payload),
                payload = payload,
                status = EventStatus.RECEIVED
            )
        )

        // 4. 이벤트 비동기 처리 실행
        processor.processAsync(event.id!!)
        return ResponseEntity.ok("수신 완료")
    }
}
