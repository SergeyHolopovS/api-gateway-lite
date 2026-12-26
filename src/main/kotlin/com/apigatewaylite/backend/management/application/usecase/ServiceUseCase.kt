package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementRouteRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.request.ServiceInput
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.ServiceView
import com.apigatewaylite.backend.service.domain.model.Service
import com.apigatewaylite.backend.route.domain.repository.RouteRefreshScheduler
import com.apigatewaylite.backend.route.infrastructure.TrustedUpstreams
import com.apigatewaylite.backend.share.ManagementFailure
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.net.URI
import java.time.Instant
import java.util.UUID

@Component
class ServiceUseCase(private val services: ManagementServiceRepository, private val routes: ManagementRouteRepository,
                     private val refresh: RouteRefreshScheduler, private val upstreams: TrustedUpstreams) {
    @Transactional(readOnly = true)
    fun list(): List<ServiceView> = services.list().map { it.view() }

    @Transactional(readOnly = true)
    fun get(id: UUID): ServiceView = entity(id).view()

    @Transactional
    fun create(input: ServiceInput): ServiceView {
        validate(input)
        if (services.existsByName(input.name)) throw ManagementFailure(409, "Service name already exists")
        val now = Instant.now()
        val saved = services.save(Service(UUID.randomUUID(), input.name, input.baseUrl, input.enabled,
            input.description, now, now))
        refresh.afterCommit()
        return saved.view()
    }

    @Transactional
    fun update(id: UUID, input: ServiceInput): ServiceView {
        validate(input)
        val service = entity(id)
        if (service.name != input.name && services.existsByName(input.name))
            throw ManagementFailure(409, "Service name already exists")
        val saved = services.save(service.copy(name = input.name, baseUrl = input.baseUrl, description = input.description,
            enabled = input.enabled, updatedAt = Instant.now()))
        refresh.afterCommit()
        return saved.view()
    }

    @Transactional
    fun delete(id: UUID) {
        entity(id)
        if (routes.existsByServiceId(id)) throw ManagementFailure(409, "Service has routes")
        services.delete(id)
        refresh.afterCommit()
    }

    private fun entity(id: UUID) = services.find(id) ?: throw ManagementFailure(404, "Resource not found")

    private fun validate(input: ServiceInput) {
        if (input.name != input.name.trim() || input.name.length > 255)
            throw ManagementFailure(400, "Invalid service name")
        val uri = try { URI(input.baseUrl) } catch (_: Exception) { throw ManagementFailure(400, "Invalid baseUrl") }
        if (uri.scheme !in setOf("http", "https") || uri.host == null || uri.userInfo != null ||
            uri.query != null || uri.fragment != null || (uri.path.isNotEmpty() && uri.path != "/"))
            throw ManagementFailure(400, "Invalid baseUrl")
        if (!upstreams.isTrusted(input.baseUrl)) throw ManagementFailure(400, "Upstream address is not trusted")
    }

    private fun Service.view() = ServiceView(id, name, baseUrl, enabled, description, createdAt, updatedAt)
}
