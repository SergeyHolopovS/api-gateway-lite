package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import jakarta.validation.constraints.*
import java.time.Instant
import java.util.UUID

data class ServiceView(val id: UUID, val name: String, val baseUrl: String, val enabled: Boolean,
                       val description: String?, val createdAt: Instant, val updatedAt: Instant)
