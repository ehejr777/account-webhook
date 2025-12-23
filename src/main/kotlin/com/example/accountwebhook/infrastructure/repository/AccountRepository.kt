package com.example.accountwebhook.infrastructure.repository

import com.example.accountwebhook.domain.account.Account
import org.springframework.data.jpa.repository.JpaRepository

/**
 * Account 엔티티 JPA Repository
 */
interface AccountRepository : JpaRepository<Account, String>
