package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.HealthView
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class HealthUseCase(private val services: ManagementServiceRepository) {
    fun get(): HealthView {
        services.count()
        return HealthView("UP", Instant.now())
    }
}
