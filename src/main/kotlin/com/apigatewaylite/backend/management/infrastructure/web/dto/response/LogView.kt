package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import com.apigatewaylite.backend.route.domain.model.HttpMethod
import jakarta.validation.constraints.*
import java.time.Instant
import java.util.UUID

data class LogView(val id: UUID, val routeId: UUID?, val requestId: String, val method: HttpMethod,
                   val path: String, val statusCode: Int, val durationMs: Long, val createdAt: Instant)
