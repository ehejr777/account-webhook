package com.example.accountwebhook.controller

import com.example.accountwebhook.application.AccountQueryService
import com.example.accountwebhook.controller.dto.AccountStatusResponse
import com.example.accountwebhook.domain.account.AccountStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

/**
 * 계정 상태 조회 컨트롤러
 *
 * Webhook 이벤트 처리 결과를 확인하기 위해
 * 특정 계정의 현재 상태(AccountStatus)를 조회하는 API를 제공한다.
 *
 * 특징:
 * - 조회 전용 API (GET)
 * - Account 엔티티 전체를 노출하지 않고 상태 값만 반환
 */
@RestController
class AccountQueryController(
    private val accountQueryService: AccountQueryService
) {

    /**
     * 계정 상태 조회
     *
     * @param accountKey
     *  - 계정을 식별하는 고유 키
     *
     * @return AccountStatus
     *  - 현재 계정의 상태 값
     *
     * 응답 예시:
     * ACTIVE
     * DELETED
     * APPLE_DELETED
     */
    @GetMapping("/accounts/{accountKey}")
    fun getAccountStatus(
        @PathVariable accountKey: String
    ): AccountStatusResponse {
        val account = accountQueryService.getAccount(accountKey)

        return AccountStatusResponse(
            accountKey = account.accountKey,
            status = account.status
        )
    }
}
