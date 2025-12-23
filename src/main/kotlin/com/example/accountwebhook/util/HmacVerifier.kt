package com.example.accountwebhook.util

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * HMAC-SHA256 서명 검증 유틸리티
 *
 * Webhook 요청의 payload와
 * X-Signature 헤더 값을 비교하여
 * 요청의 무결성을 검증한다.
 */
@Component
class HmacVerifier(
    @Value("\${WEBHOOK_SECRET}") private val secret: String
) {

    private val log = LoggerFactory.getLogger(HmacVerifier::class.java)

    /**
     * HMAC 서명 검증
     *
     * @param payload
     *  - Webhook 요청 본문(JSON 문자열)
     *
     * @param signature
     *  - X-Signature 헤더 값
     *
     * @return Boolean
     *  - 서명이 일치하면 true, 아니면 false
     */
    fun verify(payload: String, signature: String): Boolean {
        val mac = Mac.getInstance("HmacSHA256")

        val secretKey = SecretKeySpec(
            secret.toByteArray(Charsets.UTF_8),
            "HmacSHA256"
        )

        mac.init(secretKey)

        val expected = mac
            .doFinal(payload.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

        return expected == signature
    }
}
