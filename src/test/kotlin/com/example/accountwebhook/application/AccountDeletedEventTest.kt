package com.example.accountwebhook.application


import com.example.accountwebhook.domain.account.*
import com.example.accountwebhook.domain.event.*
import com.example.accountwebhook.infrastructure.repository.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class AccountDeletedEventTest {

    @Autowired lateinit var eventProcessService: EventProcessService
    @Autowired lateinit var accountRepository: AccountRepository
    @Autowired lateinit var inboxEventRepository: InboxEventRepository

    @Test
    fun `ACCOUNT_DELETED 처리 후 계정 상태가 DELETED로 변경된다`() {

        val payload = """
            {
              "eventType": "ACCOUNT_DELETED",
              "accountKey": "user_001",
              "email": "new@email.com"
            }
        """.trimIndent()

        // given
        accountRepository.save(
            Account(
                accountKey = "user_001",
                email = "new@email.com",
                status = AccountStatus.ACTIVE
            )
        )

        val event = inboxEventRepository.save(
            InboxEvent(
                eventId = "test-001",
                eventType = EventType.ACCOUNT_DELETED,
                payload = payload,
                status = EventStatus.RECEIVED
            )
        )

        // when
        eventProcessService.processAsync(event.id!!)

        // then
        val account = accountRepository.findById("user_001").get()
        assertThat(account.status).isEqualTo(AccountStatus.DELETED)
    }
}
