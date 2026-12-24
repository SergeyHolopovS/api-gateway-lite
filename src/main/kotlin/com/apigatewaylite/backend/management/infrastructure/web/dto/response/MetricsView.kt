package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import jakarta.validation.constraints.*

data class MetricsView(val totalRequests: Long, val successRate: Double?, val avgLatencyMs: Double?,
                       val series: List<MetricPoint>, val enabledServices: Long)
