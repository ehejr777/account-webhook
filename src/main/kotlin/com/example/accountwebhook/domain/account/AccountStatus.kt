package com.example.accountwebhook.domain.account

/**
 * 계정 상태를 나타내는 열거형(Enum)
 *
 * 외부 시스템(Webhook)을 통해 전달되는
 * 계정 변경 이벤트의 결과를 표현한다.
 *
 * Account 엔티티의 상태 값으로 사용되며,
 * 비즈니스 로직에서 계정의 현재 상태를 판단하는 기준이 된다.
 */
enum class AccountStatus {

    /**
     * 정상 활성 상태
     *
     * - 일반적으로 서비스 이용이 가능한 상태
     * - 초기 계정 생성 시 기본 상태
     */
    ACTIVE,

    /**
     * 일반 계정 삭제 상태
     *
     * - 사용자 또는 내부 정책에 의해 삭제된 계정
     * - 더 이상 서비스 이용 불가
     */
    DELETED,

    /**
     * Apple 계정 삭제 상태
     *
     * - Apple 연동 계정 삭제 이벤트에 의해 처리된 상태
     * - Apple 정책에 따른 별도 삭제 케이스를 구분하기 위해 사용
     */
    APPLE_DELETED
}
