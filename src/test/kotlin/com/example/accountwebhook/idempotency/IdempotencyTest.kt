package com.example.accountwebhook.idempotency

import com.example.accountwebhook.domain.event.EventStatus
import com.example.accountwebhook.domain.event.EventType
import com.example.accountwebhook.domain.event.InboxEvent
import com.example.accountwebhook.infrastructure.repository.InboxEventRepository
import jakarta.transaction.Transactional
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException

@SpringBootTest
class IdempotencyTest {

    @Autowired
    lateinit var inboxRepo: InboxEventRepository

    @Test
    fun `동일 eventId 재전송 시 중복처리방지`() {
        val eventId = "test-same-event-001"
        val payload = """
            {
              "eventType": "APPLE_ACCOUNT_DELETED",
              "accountKey": "user_002",
              "email": "new@email.com"
            }
        """.trimIndent()

        inboxRepo.save(
            InboxEvent(
                eventId = eventId,
                eventType = EventType.APPLE_ACCOUNT_DELETED,
                payload = payload,
                status = EventStatus.RECEIVED
            )
        )

        assertThatThrownBy {
            inboxRepo.save(
                InboxEvent(
                    eventId = eventId,
                    eventType = EventType.APPLE_ACCOUNT_DELETED,
                    payload = payload,
                    status = EventStatus.RECEIVED
                )
            )
        }.isInstanceOf(RuntimeException::class.java)

    }
}
