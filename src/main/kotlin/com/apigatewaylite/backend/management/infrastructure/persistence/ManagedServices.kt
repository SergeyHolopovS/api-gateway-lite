package com.apigatewaylite.backend.management.infrastructure.persistence

import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.*
import com.apigatewaylite.backend.service.infrastructure.persistence.entity.ServiceJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ManagedServices : JpaRepository<ServiceJpaEntity, UUID> {
    fun existsByName(name: String): Boolean
    fun countByEnabledTrue(): Long
}
