package com.example.accountwebhook.domain.event

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Webhook Inbox 이벤트 엔티티
 *
 * 외부 시스템에서 수신한 Webhook 이벤트를
 * 안전하게 저장하고 비동기 처리하기 위한 엔티티이다.
 *
 * Inbox 패턴을 적용하여
 * - 이벤트 유실 방지
 * - 중복 수신(idempotent) 처리
 * - 처리 상태 추적
 * 을 가능하게 한다.
 */
@Entity
@Table(
    name = "inbox_event",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_inbox_event_event_id",
            columnNames = ["event_id"]
        )
    ]
)
class InboxEvent(

    /**
     * 내부 식별자 (PK)
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    /**
     * 외부 시스템에서 전달된 이벤트 ID
     *
     * - 중복 수신 방지를 위한 고유 값
     */
    @Column(name = "event_id", nullable = false)
    val eventId: String,

    /**
     * 이벤트 유형
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    val eventType: EventType,

    /**
     * Webhook 원본 payload
     *
     * - JSON 문자열 형태
     * - 재처리 및 감사(Audit)를 위해 그대로 저장
     */
    @Lob
    @Column(name = "payload", nullable = false)
    val payload: String,

    /**
     * 이벤트 처리 상태
     *
     * - RECEIVED → PROCESSING → DONE / FAILED
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: EventStatus,

    /**
     * 처리 실패 시 에러 메시지
     */
    @Column(name = "error_message")
    var errorMessage: String? = null,

    /**
     * 이벤트 최초 수신 시각
     */
    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    /**
     * 이벤트 상태 변경 시각
     */
    @Column(name = "updated_at")
    var updatedAt: LocalDateTime? = null
)
