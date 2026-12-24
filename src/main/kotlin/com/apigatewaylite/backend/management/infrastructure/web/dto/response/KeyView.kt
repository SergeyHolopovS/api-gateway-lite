package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import jakarta.validation.constraints.*
import java.time.Instant
import java.util.UUID

data class KeyView(val id: UUID, val name: String, val active: Boolean, val expiresAt: Instant?,
                   val routeIds: Set<UUID>, val createdAt: Instant)
