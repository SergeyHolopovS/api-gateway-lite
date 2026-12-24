package com.apigatewaylite.backend.management.infrastructure.web.dto.request

import com.apigatewaylite.backend.route.domain.model.HttpMethod
import jakarta.validation.constraints.*
import java.util.UUID

data class RouteInput(
    val serviceId: UUID,
    @field:NotBlank val path: String,
    @field:NotEmpty val methods: Set<HttpMethod>,
    val stripPrefix: Boolean,
    val authRequired: Boolean,
    @field:Positive val rateLimit: Int?,
    val enabled: Boolean,
)
