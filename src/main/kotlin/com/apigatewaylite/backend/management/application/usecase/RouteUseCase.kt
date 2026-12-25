package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementKeyRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementRouteRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.request.RouteInput
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.RouteView
import com.apigatewaylite.backend.route.domain.model.Route
import com.apigatewaylite.backend.route.domain.repository.RouteRefreshScheduler
import com.apigatewaylite.backend.share.ManagementFailure
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Component
class RouteUseCase(private val routes: ManagementRouteRepository, private val services: ManagementServiceRepository,
                   private val keys: ManagementKeyRepository, private val refresh: RouteRefreshScheduler) {
    @Transactional(readOnly = true)
    fun list(): List<RouteView> = routes.list().map { it.view() }

    @Transactional(readOnly = true)
    fun get(id: UUID): RouteView = entity(id).view()

    @Transactional
    fun create(input: RouteInput): RouteView {
        validate(input)
        val now = Instant.now()
        val saved = routes.save(Route(UUID.randomUUID(), input.serviceId, input.path, input.methods,
            input.stripPrefix, input.authRequired, input.rateLimit, input.enabled, now, now))
        refresh.afterCommit()
        return saved.view()
    }

    @Transactional
    fun update(id: UUID, input: RouteInput): RouteView {
        val route = entity(id)
        validate(input, id)
        val saved = routes.save(route.copy(serviceId = input.serviceId, path = input.path, methods = input.methods,
            stripPrefix = input.stripPrefix, authRequired = input.authRequired, rateLimit = input.rateLimit,
            enabled = input.enabled, updatedAt = Instant.now()))
        refresh.afterCommit()
        return saved.view()
    }

    @Transactional
    fun delete(id: UUID) {
        entity(id)
        if (keys.hasRoute(id)) throw ManagementFailure(409, "Route is assigned to API keys")
        routes.delete(id)
        refresh.afterCommit()
    }

    private fun entity(id: UUID) = routes.find(id) ?: throw ManagementFailure(404, "Resource not found")

    private fun validate(input: RouteInput, currentId: UUID? = null) {
        if (!services.exists(input.serviceId)) throw ManagementFailure(404, "Resource not found")
        if (!input.path.startsWith('/') || ('*' in input.path &&
                    (!input.path.endsWith("/**") || '*' in input.path.dropLast(3))))
            throw ManagementFailure(400, "Invalid route path")
        if (routes.hasConflict(input.path, input.methods, currentId))
            throw ManagementFailure(409, "Route path and method already exist")
    }

    private fun Route.view() = RouteView(id, serviceId, path, methods, stripPrefix, authRequired,
        rateLimit, enabled, createdAt, updatedAt)
}
