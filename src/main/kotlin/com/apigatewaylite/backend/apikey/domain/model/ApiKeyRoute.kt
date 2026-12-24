package com.apigatewaylite.backend.apikey.domain.model

import java.util.UUID

data class ApiKeyRoute(
    val apiKeyId: UUID,
    val routeId: UUID,
)
