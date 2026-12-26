package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.HealthView
import com.apigatewaylite.backend.route.infrastructure.UpstreamCircuitBreakers
import org.springframework.stereotype.Component
import java.time.Instant

@Component
class HealthUseCase(private val services: ManagementServiceRepository, private val circuitBreakers: UpstreamCircuitBreakers) {
    fun get(): HealthView {
        services.count()
        return HealthView("UP", Instant.now(), circuitBreakers.states())
    }
}
