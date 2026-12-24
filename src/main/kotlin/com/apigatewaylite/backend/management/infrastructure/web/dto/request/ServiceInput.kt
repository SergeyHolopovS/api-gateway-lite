package com.apigatewaylite.backend.management.infrastructure.web.dto.request

import jakarta.validation.constraints.*

data class ServiceInput(
    @field:NotBlank val name: String,
    @field:NotBlank val baseUrl: String,
    val enabled: Boolean,
    val description: String? = null,
)
