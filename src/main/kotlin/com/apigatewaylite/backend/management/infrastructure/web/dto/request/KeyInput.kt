package com.apigatewaylite.backend.management.infrastructure.web.dto.request

import jakarta.validation.constraints.*
import java.time.Instant
import java.util.UUID

data class KeyInput(@field:NotBlank @field:Size(max = 255) val name: String, val expiresAt: Instant?,
                    @field:NotEmpty val routeIds: Set<UUID>)
