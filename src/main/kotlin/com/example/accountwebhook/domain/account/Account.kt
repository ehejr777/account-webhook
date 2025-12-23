package com.example.accountwebhook.domain.account

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * 계정(Account) 도메인 엔티티
 *
 * 외부 시스템(Apple / 파트너 등)과 연동되는
 * 계정의 핵심 정보를 표현한다.
 *
 * Webhook 이벤트에 의해
 * - 이메일 포워딩 정보 변경
 * - 계정 상태 변경(삭제 등)
 * 이 발생할 수 있다.
 */
@Entity
@Table(name = "account")
class Account(

    /**
     * 계정 고유 식별자
     */
    @Id
    val accountKey: String,

    /**
     * 계정 이메일 주소
     */
    var email: String? = null,

    /**
     * 계정 상태
     *
     * - ACTIVE         : 정상 계정
     * - DELETED        : 일반 삭제
     * - APPLE_DELETED  : Apple 계정 삭제
     */
    @Enumerated(EnumType.STRING)
    var status: AccountStatus,

    /**
     * 계정 생성 시각
     *
     * - 애플리케이션에서 직접 설정
     * - SQLite / H2 / MySQL 공용 전략
     */
    @Column(name = "created_at", nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now()
)
