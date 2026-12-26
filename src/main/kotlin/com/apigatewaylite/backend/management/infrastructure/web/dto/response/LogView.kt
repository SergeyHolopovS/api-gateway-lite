package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import java.time.Instant
import java.util.UUID

data class LogView(val id: UUID, val routeId: UUID?, val requestId: String, val method: String,
                   val path: String, val statusCode: Int, val durationMs: Long, val createdAt: Instant)
