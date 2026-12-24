package com.apigatewaylite.backend.service.domain.model

import java.util.UUID
import java.time.Instant

data class Service(
    val id: UUID,
    val name: String,
    val baseUrl: String,
    val enabled: Boolean,
    val description: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    init {
        require(name.isNotBlank()) { "Service name must not be blank" }
        require(baseUrl.isNotBlank()) { "Service base URL must not be blank" }
    }
}
