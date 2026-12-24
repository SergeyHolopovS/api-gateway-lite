package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import com.apigatewaylite.backend.route.domain.model.HttpMethod
import jakarta.validation.constraints.*
import java.time.Instant
import java.util.UUID

data class RouteView(val id: UUID, val serviceId: UUID, val path: String, val methods: Set<HttpMethod>,
                     val stripPrefix: Boolean, val authRequired: Boolean, val rateLimit: Int?,
                     val enabled: Boolean, val createdAt: Instant, val updatedAt: Instant)
