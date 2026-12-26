package com.apigatewaylite.backend.management.infrastructure.persistence

import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.*
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ManagedKeys : JpaRepository<ApiKeyJpaEntity, UUID> {
    fun findByKeyHash(keyHash: String): ApiKeyJpaEntity?
}
