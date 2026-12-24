package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import jakarta.validation.constraints.*
import java.time.Instant

data class MetricPoint(val bucketStart: Instant, val totalRequests: Long, val successRate: Double?, val avgLatencyMs: Double?)
