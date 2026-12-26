package com.apigatewaylite.backend.management.infrastructure.persistence.adapter

import com.apigatewaylite.backend.management.domain.repository.LogPageResult
import com.apigatewaylite.backend.management.domain.repository.ManagementLogRepository
import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedLogs
import com.apigatewaylite.backend.requestlog.domain.model.RequestLog
import com.apigatewaylite.backend.requestlog.infrastructure.persistence.entity.RequestLogJpaEntity
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
class ManagementLogAdapter(private val jpa: ManagedLogs) : ManagementLogRepository {
    override fun page(page: Int, size: Int, routeId: UUID?, statusCode: Int?, from: Instant?, to: Instant?,
                      requestId: String?, method: String?): LogPageResult {
        val result = jpa.findAll(specification(routeId, statusCode, from, to, requestId, method),
            PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))))
        return LogPageResult(result.content.map { it.domain() }, result.totalElements, result.totalPages)
    }
    override fun list(from: Instant?, to: Instant?) = jpa.findAll(specification(null, null, from, to, null, null)).map { it.domain() }
    private fun RequestLogJpaEntity.domain() = RequestLog(id, routeId, requestId, method, path, statusCode, durationMs, createdAt)
    private fun specification(routeId: UUID?, statusCode: Int?, from: Instant?, to: Instant?,
                              requestId: String?, method: String?): Specification<RequestLogJpaEntity> =
        Specification { root, _, cb -> cb.and(*listOfNotNull(
            routeId?.let { cb.equal(root.get<UUID>("routeId"), it) },
            statusCode?.let { cb.equal(root.get<Int>("statusCode"), it) },
            from?.let { cb.greaterThanOrEqualTo(root.get("createdAt"), it) },
            to?.let { cb.lessThanOrEqualTo(root.get("createdAt"), it) },
            requestId?.let { cb.equal(root.get<String>("requestId"), it) },
            method?.let { cb.equal(root.get<String>("method"), it) },
        ).toTypedArray()) }
}
