package com.apigatewaylite.backend.management.infrastructure.persistence

import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.*
import com.apigatewaylite.backend.route.infrastructure.persistence.entity.RouteJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ManagedRoutes : JpaRepository<RouteJpaEntity, UUID> {
    fun existsByServiceId(serviceId: UUID): Boolean
    fun findByServiceId(serviceId: UUID): List<RouteJpaEntity>
    fun findByPath(path: String): List<RouteJpaEntity>
}
