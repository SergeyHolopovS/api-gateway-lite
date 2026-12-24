package com.apigatewaylite.backend.apikey.infrastructure.persistence.entity

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table

@Entity
@Table(name = "api_key_routes")
open class ApiKeyRouteJpaEntity(
    @EmbeddedId
    open var id: ApiKeyRouteId,
)
