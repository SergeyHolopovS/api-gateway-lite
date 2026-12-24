package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import jakarta.validation.constraints.*
import java.time.Instant

data class HealthView(val status: String, val checkedAt: Instant)
