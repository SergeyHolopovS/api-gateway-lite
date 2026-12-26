package com.apigatewaylite.backend.requestlog.infrastructure

import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedLogs
import com.apigatewaylite.backend.requestlog.domain.model.RequestLog
import com.apigatewaylite.backend.requestlog.infrastructure.persistence.mapper.RequestLogMapper
import com.apigatewaylite.backend.route.domain.model.Route
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Component
class RequestLogRecorder(
    private val logs: ManagedLogs,
    private val mapper: RequestLogMapper,
    @param:Value("\${gateway.logs.retention-days:30}") private val retentionDays: Long,
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    init { require(retentionDays > 0) { "Log retention must be positive" } }

    fun record(requestId: String, method: String, route: Route?, status: Int, durationMs: Long) {
        try {
            val safeMethod = method.takeIf { it.matches(Regex("[A-Z]{1,32}")) } ?: "OTHER"
            val log = RequestLog(UUID.randomUUID(), route?.id, requestId, safeMethod,
                route?.path?.substringBefore('?')?.substringBefore('#') ?: "/[unmatched]",
                status, durationMs, Instant.now())
            logs.save(mapper.toJpaEntity(log))
        } catch (ex: RuntimeException) {
            logger.warn("Could not persist request log for requestId={}", requestId, ex)
        }
    }

    @Scheduled(cron = "\${gateway.logs.cleanup-cron:0 0 3 * * *}")
    @Transactional
    fun removeExpired() {
        logs.deleteByCreatedAtBefore(Instant.now().minus(retentionDays, ChronoUnit.DAYS))
    }
}
