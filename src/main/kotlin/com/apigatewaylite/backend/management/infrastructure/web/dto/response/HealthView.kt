package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import java.time.Instant

data class HealthView(val status: String, val checkedAt: Instant, val upstreamCircuits: Map<String, String> = emptyMap())
