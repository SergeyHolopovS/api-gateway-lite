package com.apigatewaylite.backend.service.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "services")
open class ServiceJpaEntity(
    @Id @Column(name = "id", nullable = false)
    open var id: UUID,
    @Column(name = "name", nullable = false, unique = true, length = 255)
    open var name: String,
    @Column(name = "base_url", nullable = false, columnDefinition = "text")
    open var baseUrl: String,
    @Column(name = "description", columnDefinition = "text")
    open var description: String?,
    @Column(name = "enabled", nullable = false)
    open var enabled: Boolean,
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    open var createdAt: Instant,
    @Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
    open var updatedAt: Instant,
)
