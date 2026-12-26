package com.apigatewaylite.backend.route.infrastructure

import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.micrometer.tagged.TaggedCircuitBreakerMetrics
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component
import org.springframework.web.servlet.function.ServerResponse
import java.time.Duration
import java.util.UUID

@Component
class UpstreamCircuitBreakers(meters: MeterRegistry) {
    private val config = CircuitBreakerConfig.custom()
        .slidingWindowSize(10)
        .minimumNumberOfCalls(5)
        .failureRateThreshold(50f)
        .waitDurationInOpenState(Duration.ofSeconds(30))
        .permittedNumberOfCallsInHalfOpenState(3)
        .recordResult { result -> result is ServerResponse && result.statusCode().is5xxServerError }
        .build()
    private val registry = CircuitBreakerRegistry.of(config)

    init {
        TaggedCircuitBreakerMetrics.ofCircuitBreakerRegistry(registry).bindTo(meters)
    }

    fun forService(id: UUID): CircuitBreaker = registry.circuitBreaker(id.toString())

    fun states(): Map<String, String> = registry.allCircuitBreakers.associate { it.name to it.state.name }
}
