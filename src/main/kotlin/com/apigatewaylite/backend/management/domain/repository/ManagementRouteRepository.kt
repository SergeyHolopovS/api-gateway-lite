package com.apigatewaylite.backend.management.domain.repository

import com.apigatewaylite.backend.route.domain.model.Route
import java.util.UUID

interface ManagementRouteRepository {
    fun list(): List<Route>
    fun find(id: UUID): Route?
    fun save(route: Route): Route
    fun delete(id: UUID)
    fun exists(id: UUID): Boolean
    fun existsByServiceId(serviceId: UUID): Boolean
}
