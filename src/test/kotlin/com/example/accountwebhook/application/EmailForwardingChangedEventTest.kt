package com.example.accountwebhook.application

import com.example.accountwebhook.domain.account.*
import com.example.accountwebhook.domain.event.*
import com.example.accountwebhook.infrastructure.repository.*
import jakarta.transaction.Transactional
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class EmailForwardingChangedEventTest {

    @Autowired lateinit var eventProcessService: EventProcessService
    @Autowired lateinit var accountRepository: AccountRepository
    @Autowired lateinit var inboxEventRepository: InboxEventRepository

    @Test
    fun `EMAIL_FORWARDING_CHANGED 처리 후 계정 이메일이 갱신된다`() {

        val payload = """
            {
              "eventType": "EMAIL_FORWARDING_CHANGED",
              "accountKey": "user_002",
              "email": "new@test.com"
            }
        """.trimIndent()

        // given
        accountRepository.save(
            Account(
                accountKey = "user_002",
                email = "old@test.com",
                status = AccountStatus.ACTIVE
            )
        )

        val event = inboxEventRepository.save(
            InboxEvent(
                eventId = "test-002",
                eventType = EventType.EMAIL_FORWARDING_CHANGED,
                payload = payload,
                status = EventStatus.RECEIVED
            )
        )

        // when
        eventProcessService.processAsync(event.id!!)

        // then
        val account = accountRepository.findById("user_002").get()
        assertThat(account.email).isEqualTo("new@test.com")
    }
}