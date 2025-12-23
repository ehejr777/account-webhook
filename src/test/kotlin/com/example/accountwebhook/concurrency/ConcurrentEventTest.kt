package com.example.accountwebhook.concurrency

import com.example.accountwebhook.domain.event.EventStatus
import com.example.accountwebhook.domain.event.EventType
import com.example.accountwebhook.domain.event.InboxEvent
import com.example.accountwebhook.infrastructure.repository.InboxEventRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@SpringBootTest
class ConcurrentEventTest {

    @Autowired
    lateinit var inboxRepo: InboxEventRepository

    @Test
    fun `동일 eventId 동시 요청 시 하나만 성공_추가테스트`() {
        val executor = Executors.newFixedThreadPool(5)
        val eventId = "test-concurrent-001"
        val payload = """
            {
              "eventType": "APPLE_ACCOUNT_DELETED",
              "accountKey": "user_002",
              "email": "new@email.com"
            }
        """.trimIndent()

        repeat(5) {
            executor.submit {
                try {
                    inboxRepo.save(
                        InboxEvent(
                            eventId = eventId,
                            eventType = EventType.APPLE_ACCOUNT_DELETED,
                            payload = payload,
                            status = EventStatus.RECEIVED
                        )
                    )
                } catch (_: Exception) {}
            }
        }

        executor.shutdown()
        executor.awaitTermination(2, TimeUnit.SECONDS)

        val count = inboxRepo.count()
        assertThat(count).isEqualTo(1)
    }
}
