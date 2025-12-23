package com.example.accountwebhook.domain.event

/**
 * Webhook 이벤트 유형
 */
enum class EventType {

    /** 계정 이메일 포워딩 변경 */
    EMAIL_FORWARDING_CHANGED,

    /** 일반 계정 삭제 */
    ACCOUNT_DELETED,

    /** Apple 계정 삭제 */
    APPLE_ACCOUNT_DELETED
}
