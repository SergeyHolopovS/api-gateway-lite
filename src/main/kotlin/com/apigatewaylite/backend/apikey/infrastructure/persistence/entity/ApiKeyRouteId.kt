package com.apigatewaylite.backend.apikey.infrastructure.persistence.entity

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.UUID

@Embeddable
data class ApiKeyRouteId(
    @Column(name = "api_key_id", nullable = false)
    var apiKeyId: UUID,
    @Column(name = "route_id", nullable = false)
    var routeId: UUID,
) : Serializable
