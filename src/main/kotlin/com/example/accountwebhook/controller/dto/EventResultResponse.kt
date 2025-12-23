package com.example.accountwebhook.controller.dto

import com.example.accountwebhook.domain.event.EventStatus
import com.example.accountwebhook.domain.event.EventType
import java.time.LocalDateTime

data class EventResultResponse(
    val eventId: String,
    val eventType: EventType,
    val status: EventStatus,
    val errorMessage: String?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime?
)