package com.example.accountwebhook.application

import com.example.accountwebhook.domain.event.*
import com.example.accountwebhook.infrastructure.repository.*
import jakarta.transaction.Transactional
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class EventFailureTest {

    @Autowired lateinit var eventProcessService: EventProcessService
    @Autowired lateinit var inboxEventRepository: InboxEventRepository

    @Test
    fun `처리 실패 시 이벤트 상태는 FAILED이고 error_message가 저장된다`() {
        val payload = """
            {
              "eventType": "APPLE_ACCOUNT_DELETED",
              "accountKey": "not-exist",
              "email": "new@email.com"
            }
        """.trimIndent()

        // given (존재하지 않는 계정)
        val event = inboxEventRepository.save(
            InboxEvent(
                eventId = "test-003",
                eventType = EventType.APPLE_ACCOUNT_DELETED,
                payload = payload,
                status = EventStatus.RECEIVED
            )
        )

        // when
        eventProcessService.processAsync(event.id!!)

        // then
        val failedEvent = inboxEventRepository.findById(event.id!!).get()
        assertThat(failedEvent.status).isEqualTo(EventStatus.FAILED)
        assertThat(failedEvent.errorMessage).isNotBlank
    }
}
