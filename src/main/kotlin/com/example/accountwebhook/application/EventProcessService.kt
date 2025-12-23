package com.example.accountwebhook.application

import com.example.accountwebhook.domain.account.AccountStatus
import com.example.accountwebhook.domain.event.EventStatus
import com.example.accountwebhook.domain.event.EventType
import com.example.accountwebhook.infrastructure.repository.AccountRepository
import com.example.accountwebhook.infrastructure.repository.InboxEventRepository
import com.example.accountwebhook.util.EventPayloadParser
import jakarta.transaction.Transactional
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service

/**
 * Webhook 이벤트 비동기 처리 서비스
 *
 * InboxEvent 테이블에 저장된 이벤트를 기반으로
 * 실제 비즈니스 로직을 수행하고,
 * 이벤트 처리 상태를 갱신하는 역할을 담당한다.
 *
 * 처리 흐름:
 * 1. 이벤트 상태를 PROCESSING 으로 변경
 * 2. 이벤트 타입(EventType)에 따라 계정 상태 또는 데이터 변경
 * 3. 성공 시 DONE, 실패 시 FAILED 로 상태 갱신
 *
 * 특징:
 * - @Async 를 사용하여 Webhook 수신 API와 처리 로직을 분리
 * - @Transactional 로 이벤트 상태 변경과 계정 변경을 하나의 트랜잭션으로 처리
 * - 중복/재시도 시 상태 기반으로 idempotent 처리 가능
 */
@Service
class EventProcessService(
    private val inboxRepo: InboxEventRepository,
    private val accountRepo: AccountRepository,
    private val eventPayloadParser: EventPayloadParser
) {

    /**
     * Webhook 이벤트 비동기 처리 메서드
     *
     * @param eventId
     *  - InboxEvent 테이블에 저장된 이벤트의 식별자
     *
     * 동작 방식:
     * - 이벤트를 조회한 뒤 처리 상태를 PROCESSING 으로 변경
     * - 이벤트 타입에 따라 계정 정보 수정
     * - 처리 성공 시 DONE, 예외 발생 시 FAILED 로 상태 변경
     *
     * 주의:
     * - 비동기 메서드이므로 호출자는 즉시 응답을 받으며,
     *   실제 처리는 별도의 스레드에서 수행된다.
     */
    @Async
    @Transactional
    fun processAsync(eventId: Long) {
        val event = inboxRepo.findById(eventId).get()

        try {
            // 이벤트 처리 시작
            event.status = EventStatus.PROCESSING

            when (event.eventType) {

                /**
                 * 이메일 포워딩 변경 이벤트
                 * - payload 에서 accountKey, email 파싱
                 * - 해당 계정의 이메일 정보 갱신
                 */
                EventType.EMAIL_FORWARDING_CHANGED -> {
                    val (accountKey, email) =
                        eventPayloadParser.parseEmailEvent(event.payload)

                    val account = accountRepo.findById(accountKey).get()
                    account.email = email
                }

                /**
                 * 일반 계정 삭제 이벤트
                 * - 계정 상태를 DELETED 로 변경
                 */
                EventType.ACCOUNT_DELETED -> {
                    accountRepo
                        .findById(eventPayloadParser.parseAccountKey(event.payload))
                        .get()
                        .status = AccountStatus.DELETED
                }

                /**
                 * Apple 계정 삭제 이벤트
                 * - 계정 상태를 APPLE_DELETED 로 변경
                 */
                EventType.APPLE_ACCOUNT_DELETED -> {
                    accountRepo
                        .findById(eventPayloadParser.parseAccountKey(event.payload))
                        .get()
                        .status = AccountStatus.APPLE_DELETED
                }
            }

            // 이벤트 처리 완료
            event.status = EventStatus.DONE
        } catch (e: Exception) {
            // 처리 실패 시 상태 및 에러 메시지 저장
            event.status = EventStatus.FAILED
            event.errorMessage = e.message
        }
    }
}
