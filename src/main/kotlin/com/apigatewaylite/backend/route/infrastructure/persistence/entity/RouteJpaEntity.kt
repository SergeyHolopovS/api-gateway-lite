package com.apigatewaylite.backend.route.infrastructure.persistence.entity

import com.apigatewaylite.backend.route.domain.model.HttpMethod
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "routes")
open class RouteJpaEntity(
    @Id @Column(name = "id", nullable = false)
    open var id: UUID,
    @Column(name = "service_id", nullable = false)
    open var serviceId: UUID,
    @Column(name = "path", nullable = false, columnDefinition = "text")
    open var path: String,
    @Column(name = "strip_prefix", nullable = false)
    open var stripPrefix: Boolean,
    @Column(name = "auth_required", nullable = false)
    open var authRequired: Boolean,
    @Column(name = "rate_limit")
    open var rateLimit: Int?,
    @Column(name = "enabled", nullable = false)
    open var enabled: Boolean,
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    open var createdAt: Instant,
    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
    open var updatedAt: Instant,
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "route_methods", joinColumns = [JoinColumn(name = "route_id")])
    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 10)
    open var methods: MutableSet<HttpMethod>,
)
