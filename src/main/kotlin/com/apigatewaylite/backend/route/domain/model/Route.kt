package com.apigatewaylite.backend.route.domain.model

import java.util.UUID
import java.time.Instant

data class Route(
    val id: UUID,
    val serviceId: UUID,
    val path: String,
    val methods: Set<HttpMethod>,
    val stripPrefix: Boolean,
    val authRequired: Boolean,
    val rateLimit: Int?,
    val enabled: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    init {
        require(path.startsWith('/')) { "Route path must start with /" }
        require('*' !in path || (path.endsWith("/**") && path.dropLast(3).none { it == '*' })) {
            "Only a trailing /** wildcard is supported"
        }
        require(methods.isNotEmpty()) { "Route must allow at least one method" }
        require(rateLimit == null || rateLimit > 0) { "Rate limit must be positive" }
    }
}
