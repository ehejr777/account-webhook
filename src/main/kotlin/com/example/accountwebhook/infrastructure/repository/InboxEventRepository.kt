package com.example.accountwebhook.infrastructure.repository

import com.example.accountwebhook.domain.event.InboxEvent
import org.springframework.data.jpa.repository.JpaRepository

/**
 * InboxEvent 엔티티 JPA Repository
 */
interface InboxEventRepository : JpaRepository<InboxEvent, Long> {

    fun findByEventId(eventId: String): InboxEvent?
}
