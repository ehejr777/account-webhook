package com.example.accountwebhook.util

import com.example.accountwebhook.application.dto.EmailForwardingChangedPayload
import com.example.accountwebhook.domain.event.EventType
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component

/**
 * Webhook payload 파싱 유틸리티
 *
 * JSON 문자열 형태의 Webhook payload를
 * 이벤트 처리에 필요한 값으로 변환한다.
 */
@Component
class EventPayloadParser(
    private val objectMapper: ObjectMapper
) {

    /**
     * 이메일 포워딩 변경 이벤트 payload 파싱
     */
    fun parseEmailEvent(payload: String): EmailForwardingChangedPayload {
        return objectMapper.readValue(
            payload,
            EmailForwardingChangedPayload::class.java
        )
    }

    /**
     * payload 에서 accountKey 추출
     */
    fun parseAccountKey(payload: String): String {
        val node = objectMapper.readTree(payload)
        return node["accountKey"].asText()
    }

    /**
     * payload 에서 이벤트 타입(eventType) 추출
     */
    fun extractType(payload: String): EventType {
        val node = objectMapper.readTree(payload)

        val typeText = node["eventType"]?.asText()
            ?: throw IllegalArgumentException("eventType is missing")

        return try {
            EventType.valueOf(typeText)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException("Unsupported eventType: $typeText")
        }
    }
}
