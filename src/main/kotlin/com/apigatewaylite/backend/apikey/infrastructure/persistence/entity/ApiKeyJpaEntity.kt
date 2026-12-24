package com.apigatewaylite.backend.apikey.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "api_keys")
open class ApiKeyJpaEntity(
    @Id @Column(name = "id", nullable = false)
    open var id: UUID,
    @Column(name = "name", nullable = false, length = 255)
    open var name: String,
    @Column(name = "key_hash", nullable = false, unique = true, columnDefinition = "text")
    open var keyHash: String,
    @Column(name = "expires_at", columnDefinition = "timestamptz")
    open var expiresAt: Instant?,
    @Column(name = "active", nullable = false)
    open var active: Boolean,
    @Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
    open var createdAt: Instant,
)
