package com.apigatewaylite.backend.management.infrastructure.persistence

import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.*
import com.apigatewaylite.backend.route.infrastructure.persistence.entity.RouteJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ManagedKeyRoutes : JpaRepository<ApiKeyRouteJpaEntity, ApiKeyRouteId> {
    fun findByIdApiKeyId(apiKeyId: UUID): List<ApiKeyRouteJpaEntity>
    fun existsByIdRouteId(routeId: UUID): Boolean
    fun existsByIdApiKeyIdAndIdRouteId(apiKeyId: UUID, routeId: UUID): Boolean
}
