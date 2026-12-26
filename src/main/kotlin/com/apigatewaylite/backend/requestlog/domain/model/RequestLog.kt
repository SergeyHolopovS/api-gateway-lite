package com.apigatewaylite.backend.requestlog.domain.model

import java.time.Instant
import java.util.UUID

data class RequestLog(
    val id: UUID,
    val routeId: UUID?,
    val requestId: String,
    val method: String,
    val path: String,
    val statusCode: Int,
    val durationMs: Long,
    val createdAt: Instant,
) {
    init {
        require(requestId.isNotBlank()) { "Request ID must not be blank" }
        require(path.startsWith('/')) { "Request path must start with /" }
        require(statusCode in 100..599) { "Status code must be between 100 and 599" }
        require(durationMs >= 0) { "Duration must not be negative" }
    }
}
