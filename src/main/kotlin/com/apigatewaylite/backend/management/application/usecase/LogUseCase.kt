package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementLogRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.LogPage
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.LogView
import com.apigatewaylite.backend.requestlog.domain.model.RequestLog
import com.apigatewaylite.backend.share.ManagementFailure
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Component
class LogUseCase(private val logs: ManagementLogRepository) {
    @Transactional(readOnly = true)
    fun get(page: Int, size: Int, routeId: UUID?, statusCode: Int?, from: Instant?, to: Instant?,
            requestId: String?, method: String?): LogPage {
        if (page < 0 || size !in 1..100 || (statusCode != null && statusCode !in 100..599) ||
            (requestId != null && runCatching { UUID.fromString(requestId) }.isFailure) ||
            (method != null && !method.matches(Regex("[A-Z]{1,32}"))))
            throw ManagementFailure(400, "Invalid log filters or pagination")
        validateRange(from, to)
        val result = logs.page(page, size, routeId, statusCode, from, to, requestId, method)
        return LogPage(result.items.map { it.view() }, page, size, result.totalElements, result.totalPages)
    }

    private fun RequestLog.view() = LogView(id, routeId, requestId, method, path, statusCode, durationMs, createdAt)
}

internal fun validateRange(from: Instant?, to: Instant?) {
    if (from != null && to != null && from.isAfter(to))
        throw ManagementFailure(400, "from must not be after to")
}
