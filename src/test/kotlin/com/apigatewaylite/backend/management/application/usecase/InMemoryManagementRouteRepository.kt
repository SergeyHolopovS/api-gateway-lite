package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementRouteRepository
import com.apigatewaylite.backend.route.domain.model.HttpMethod
import com.apigatewaylite.backend.route.domain.model.Route
import java.util.UUID

class InMemoryManagementRouteRepository : ManagementRouteRepository {
    private val entries = mutableMapOf<UUID, Route>()
    override fun list() = entries.values.sortedWith(compareBy(Route::path, Route::id))
    override fun find(id: UUID) = entries[id]
    override fun save(route: Route): Route { entries[route.id] = route; return route }
    override fun delete(id: UUID) { entries.remove(id) }
    override fun exists(id: UUID) = entries.containsKey(id)
    override fun existsByServiceId(serviceId: UUID) = entries.values.any { it.serviceId == serviceId }
    override fun hasConflict(path: String, methods: Set<HttpMethod>, excludingId: UUID?) =
        entries.values.any { it.id != excludingId && it.path == path && it.methods.any(methods::contains) }
}
