package com.example.accountwebhook.application

import com.example.accountwebhook.domain.account.Account
import com.example.accountwebhook.domain.account.AccountStatus
import com.example.accountwebhook.infrastructure.repository.AccountRepository
import org.springframework.stereotype.Service

/**
 * 계정 조회 전용 서비스
 *
 * 계정의 현재 상태(AccountStatus)를 조회하는 책임만 가진다.
 * Webhook 처리 결과 조회 API 등에서 사용된다.
 *
 * - Command(변경) 로직과 Query(조회) 로직을 분리하기 위한 서비스
 * - Account 엔티티 전체를 노출하지 않고 상태 값만 반환한다
 */
@Service
class AccountQueryService(
    private val accountRepository: AccountRepository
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
     * @throws IllegalArgumentException
     *  - accountKey에 해당하는 계정이 존재하지 않을 경우 발생
     */
    fun getAccount(accountKey: String): Account {
        return accountRepository.findById(accountKey)
            .orElseThrow { IllegalArgumentException("Account not found: $accountKey") }
    }
}
