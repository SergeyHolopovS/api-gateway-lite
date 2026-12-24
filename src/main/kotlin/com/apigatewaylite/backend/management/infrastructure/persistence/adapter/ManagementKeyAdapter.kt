package com.apigatewaylite.backend.management.infrastructure.persistence.adapter

import com.apigatewaylite.backend.apikey.domain.model.ApiKey
import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.*
import com.apigatewaylite.backend.management.domain.repository.ManagementKeyRepository
import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedKeyRoutes
import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedKeys
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ManagementKeyAdapter(private val jpa: ManagedKeys, private val routes: ManagedKeyRoutes) : ManagementKeyRepository {
    override fun list() = jpa.findAll(Sort.by("name", "id")).map { it.domain() }
    override fun find(id: UUID) = jpa.findById(id).orElse(null)?.domain()
    override fun save(key: ApiKey) = jpa.save(ApiKeyJpaEntity(key.id, key.name, key.keyHash,
        key.expiresAt, key.active, key.createdAt)).domain()
    override fun routeIds(keyId: UUID) = routes.findByIdApiKeyId(keyId).map { it.id.routeId }.toSet()
    override fun attachRoutes(keyId: UUID, routeIds: Set<UUID>) {
        routeIds.forEach { routes.save(ApiKeyRouteJpaEntity(ApiKeyRouteId(keyId, it))) }
    }
    override fun hasRoute(routeId: UUID) = routes.existsByIdRouteId(routeId)
    private fun ApiKeyJpaEntity.domain() = ApiKey(id, name, keyHash, expiresAt, active, createdAt)
}
