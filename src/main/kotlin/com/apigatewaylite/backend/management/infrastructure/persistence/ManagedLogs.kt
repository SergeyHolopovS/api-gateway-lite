package com.apigatewaylite.backend.management.infrastructure.persistence

import com.apigatewaylite.backend.requestlog.infrastructure.persistence.entity.RequestLogJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import java.time.Instant
import java.util.UUID

interface ManagedLogs : JpaRepository<RequestLogJpaEntity, UUID>, JpaSpecificationExecutor<RequestLogJpaEntity> {
    fun deleteByCreatedAtBefore(cutoff: Instant): Long
}
