package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementLogRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.MetricPoint
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.MetricsView
import com.apigatewaylite.backend.requestlog.domain.model.RequestLog
import com.apigatewaylite.backend.share.ManagementFailure
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit

@Component
class MetricsUseCase(private val logs: ManagementLogRepository, private val services: ManagementServiceRepository) {
    @Transactional(readOnly = true)
    fun get(from: Instant?, to: Instant?, bucket: String): MetricsView {
        validateRange(from, to)
        val unit = when (bucket) {
            "minute" -> ChronoUnit.MINUTES
            "hour" -> ChronoUnit.HOURS
            "day" -> ChronoUnit.DAYS
            else -> throw ManagementFailure(400, "bucket must be minute, hour or day")
        }
        val rows = logs.list(from, to)
        val series = rows.groupBy { it.createdAt.truncatedTo(unit) }.toSortedMap().map { (start, group) ->
            MetricPoint(start, group.size.toLong(), successRate(group), average(group))
        }
        return MetricsView(rows.size.toLong(), successRate(rows), average(rows), series, services.countEnabled())
    }

    private fun successRate(rows: List<RequestLog>): Double? =
        if (rows.isEmpty()) null else rows.count { it.statusCode in 200..399 }.toDouble() / rows.size
    private fun average(rows: List<RequestLog>): Double? =
        if (rows.isEmpty()) null else rows.map { it.durationMs }.average()
}
