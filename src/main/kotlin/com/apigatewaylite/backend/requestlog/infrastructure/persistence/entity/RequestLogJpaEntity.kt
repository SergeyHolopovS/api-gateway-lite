package com.apigatewaylite.backend.requestlog.infrastructure.persistence.entity

import com.apigatewaylite.backend.route.domain.model.HttpMethod
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "request_logs")
open class RequestLogJpaEntity(
    @Id @Column(name = "id", nullable = false)
    open var id: UUID,
    @Column(name = "route_id")
    open var routeId: UUID?,
    @Column(name = "request_id", nullable = false, length = 255)
    open var requestId: String,
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 10)
    open var method: HttpMethod,
    @Column(name = "path", nullable = false, columnDefinition = "text")
    open var path: String,
    @Column(name = "status_code", nullable = false)
    open var statusCode: Int,
    @Column(name = "duration_ms", nullable = false)
    open var durationMs: Long,
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    open var createdAt: Instant,
)
