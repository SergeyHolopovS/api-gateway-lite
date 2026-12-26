package com.apigatewaylite.backend.management.domain.repository

import com.apigatewaylite.backend.requestlog.domain.model.RequestLog
import java.time.Instant
import java.util.UUID

interface ManagementLogRepository {
    fun page(page: Int, size: Int, routeId: UUID?, statusCode: Int?, from: Instant?, to: Instant?,
             requestId: String?, method: String?): LogPageResult
    fun list(from: Instant?, to: Instant?): List<RequestLog>
}
