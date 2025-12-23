package com.example.accountwebhook.controller.dto

import com.example.accountwebhook.domain.account.AccountStatus

data class AccountStatusResponse(
    val accountKey: String,
    val status: AccountStatus
)
