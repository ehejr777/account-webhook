package com.example.accountwebhook.application

import com.example.accountwebhook.domain.event.InboxEvent
import com.example.accountwebhook.infrastructure.repository.InboxEventRepository
import org.springframework.stereotype.Service

/**
 * Webhook 이벤트 조회 전용 서비스
 *
 * Webhook 수신 후 저장된 InboxEvent의
 * 처리 상태, 에러 메시지 등을 조회하는 역할을 담당한다.
 *
 * - 이벤트 처리 결과 조회 API에서 사용됨
 * - Command(이벤트 처리) 로직과 분리된 Query 서비스
 */
@Service
class EventQueryService(
    private val inboxEventRepository: InboxEventRepository
) {

    /**
     * 이벤트 조회
     *
     * @param eventId
     *  - 외부 시스템에서 전달된 이벤트의 고유 식별자
     *  - InboxEvent.eventId 컬럼과 매핑됨
     *
     * @return InboxEvent
     *  - 저장된 이벤트 엔티티
     *
     * @throws IllegalArgumentException
     *  - 해당 eventId에 대한 이벤트가 존재하지 않을 경우 발생
     */
    fun getEvent(eventId: String): InboxEvent {
        return inboxEventRepository.findByEventId(eventId)
            ?: throw IllegalArgumentException("Event not found: $eventId")
    }
}
