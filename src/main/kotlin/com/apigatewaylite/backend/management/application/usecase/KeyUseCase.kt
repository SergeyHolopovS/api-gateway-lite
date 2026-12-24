package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.apikey.domain.model.ApiKey
import com.apigatewaylite.backend.management.domain.repository.ManagementKeyRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementRouteRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.request.KeyInput
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.CreatedKeyView
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.KeyView
import com.apigatewaylite.backend.share.ManagementFailure
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64
import java.util.UUID

@Component
class KeyUseCase(private val keys: ManagementKeyRepository, private val routes: ManagementRouteRepository) {
    @Transactional(readOnly = true)
    fun list(): List<KeyView> = keys.list().map { it.view() }

    @Transactional
    fun create(input: KeyInput): CreatedKeyView {
        if (input.expiresAt != null && !input.expiresAt.isAfter(Instant.now()))
            throw ManagementFailure(400, "expiresAt must be in the future")
        input.routeIds.forEach { if (!routes.exists(it)) throw ManagementFailure(404, "Resource not found") }
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val secret = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        val hash = MessageDigest.getInstance("SHA-256").digest(secret.toByteArray())
            .joinToString("") { "%02x".format(it) }
        val key = keys.save(ApiKey(UUID.randomUUID(), input.name, hash, input.expiresAt, true, Instant.now()))
        keys.attachRoutes(key.id, input.routeIds)
        return CreatedKeyView(key.id, key.name, key.active, key.expiresAt, input.routeIds, key.createdAt, secret)
    }

    @Transactional
    fun revoke(id: UUID) {
        val key = keys.find(id) ?: throw ManagementFailure(404, "Resource not found")
        keys.save(key.copy(active = false))
    }

    private fun ApiKey.view() = KeyView(id, name, active, expiresAt, keys.routeIds(id), createdAt)
}
