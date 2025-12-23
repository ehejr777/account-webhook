package com.example.accountwebhook.controller

import com.example.accountwebhook.application.EventQueryService
import com.example.accountwebhook.controller.dto.EventResultResponse
import com.example.accountwebhook.domain.event.InboxEvent
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

/**
 * Webhook 이벤트 조회 컨트롤러
 *
 * Webhook 수신 이후 저장된 InboxEvent의
 * 처리 상태, 에러 메시지 등을 조회하기 위한 API를 제공한다.
 *
 * - 비동기 처리 결과 확인 용도
 * - 이벤트 재전송/중복 처리 디버깅 용도
 */
@RestController
class EventQueryController(
    private val eventQueryService: EventQueryService
) {

    @GetMapping("/inbox/events/{eventId}")
    fun getEvent(
        @PathVariable eventId: String
    ): EventResultResponse {

        val event = eventQueryService.getEvent(eventId)

        return EventResultResponse(
            eventId = event.eventId,
            eventType = event.eventType,
            status = event.status,
            errorMessage = event.errorMessage,
            createdAt = event.createdAt,
            updatedAt = event.updatedAt
        )
    }
}
