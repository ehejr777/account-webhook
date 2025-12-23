package com.example.accountwebhook.signature

import com.example.accountwebhook.util.HmacVerifier
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest(
    properties = ["WEBHOOK_SECRET=test-secret-key"]
)
class HmacVerifierTest {

    @Autowired
    lateinit var verifier: HmacVerifier

    @Test
    fun `서명 검증 성공`() {
        val payload = """{ "eventType": "ACCOUNT_DELETED", "accountKey": "user_002", "email": "new@email.com" }"""
        val signature = "176b9d7c1b13bb42dde398afd32f1f2b5766a396ce58434f02e7a0edbdd46c81" // 미리 계산한 정상 HMAC

        assertThat(verifier.verify(payload, signature)).isTrue()
    }

    @Test
    fun `서명 검증 실패`() {
        val payload = """
            {
              "eventType": "ACCOUNT_DELETED",
              "accountKey": "user_002",
              "email": "new@email.com"
            }
        """.trimIndent()
        val wrongSignature = "invalid"

        assertThat(verifier.verify(payload, wrongSignature)).isFalse()
    }
}
