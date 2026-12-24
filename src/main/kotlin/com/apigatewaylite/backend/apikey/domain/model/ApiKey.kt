package com.apigatewaylite.backend.apikey.domain.model

import java.time.Instant
import java.util.UUID

data class ApiKey(
    val id: UUID,
    val name: String,
    val keyHash: String,
    val expiresAt: Instant?,
    val active: Boolean,
    val createdAt: Instant,
) {
    init {
        require(name.isNotBlank()) { "API key name must not be blank" }
        require(keyHash.isNotBlank()) { "API key hash must not be blank" }
    }
}
