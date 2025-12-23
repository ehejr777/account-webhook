package com.example.accountwebhook.application.dto

/**
 * EMAIL_FORWARDING_CHANGED 이벤트 Webhook payload DTO
 *
 * 외부 시스템에서 전달되는 계정 이메일 포워딩 변경 이벤트의
 * 본문(JSON payload)을 표현한다.
 *
 * 예시 payload:
 * {
 *   "accountKey": "user_123",
 *   "email": "new@email.com"
 * }
 *
 * @property accountKey
 *  - 계정을 식별하기 위한 고유 키
 *  - 내부 Account 엔티티의 PK 또는 비즈니스 키로 사용됨
 *
 * @property email
 *  - 새로 설정된 이메일 포워딩 주소
 *  - null 불가, 유효한 이메일 형식이어야 함
 */
data class EmailForwardingChangedPayload(
    val accountKey: String,
    val email: String
)
