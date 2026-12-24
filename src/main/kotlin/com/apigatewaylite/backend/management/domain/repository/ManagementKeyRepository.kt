package com.apigatewaylite.backend.management.domain.repository

import com.apigatewaylite.backend.apikey.domain.model.ApiKey
import java.util.UUID

interface ManagementKeyRepository {
    fun list(): List<ApiKey>
    fun find(id: UUID): ApiKey?
    fun save(key: ApiKey): ApiKey
    fun routeIds(keyId: UUID): Set<UUID>
    fun attachRoutes(keyId: UUID, routeIds: Set<UUID>)
    fun hasRoute(routeId: UUID): Boolean
}
