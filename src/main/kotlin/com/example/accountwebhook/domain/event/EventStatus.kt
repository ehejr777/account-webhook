package com.example.accountwebhook.domain.event

/**
 * Webhook 이벤트 처리 상태
 */
enum class EventStatus {

    /** Webhook 수신 완료 (아직 처리 전) */
    RECEIVED,

    /** 이벤트 처리 중 */
    PROCESSING,

    /** 이벤트 처리 완료 */
    DONE,

    /** 이벤트 처리 실패 */
    FAILED
}
