package com.apigatewaylite.backend.management.infrastructure.persistence.adapter

import com.apigatewaylite.backend.management.domain.repository.ManagementRouteRepository
import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedRoutes
import com.apigatewaylite.backend.route.domain.model.Route
import com.apigatewaylite.backend.route.domain.model.HttpMethod
import com.apigatewaylite.backend.route.infrastructure.persistence.entity.RouteJpaEntity
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ManagementRouteAdapter(private val jpa: ManagedRoutes) : ManagementRouteRepository {
    override fun list() = jpa.findAll(Sort.by("path", "id")).map { it.domain() }
    override fun find(id: UUID) = jpa.findById(id).orElse(null)?.domain()
    override fun save(route: Route) = jpa.save(RouteJpaEntity(route.id, route.serviceId, route.path,
        route.stripPrefix, route.authRequired, route.rateLimit, route.enabled, route.createdAt,
        route.updatedAt, route.methods.toMutableSet())).domain()
    override fun delete(id: UUID) = jpa.deleteById(id)
    override fun exists(id: UUID) = jpa.existsById(id)
    override fun existsByServiceId(serviceId: UUID) = jpa.existsByServiceId(serviceId)
    override fun hasConflict(path: String, methods: Set<HttpMethod>, excludingId: UUID?) =
        jpa.findByPath(path).any { it.id != excludingId && it.methods.any(methods::contains) }
    private fun RouteJpaEntity.domain() = Route(id, serviceId, path, methods.toSet(), stripPrefix,
        authRequired, rateLimit, enabled, createdAt, updatedAt)
}
