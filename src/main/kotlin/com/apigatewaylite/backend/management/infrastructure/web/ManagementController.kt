package com.apigatewaylite.backend.management.infrastructure.web

import com.apigatewaylite.backend.management.infrastructure.web.dto.request.*
import com.apigatewaylite.backend.management.infrastructure.web.dto.response.*

import com.apigatewaylite.backend.management.application.usecase.*
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/management", produces = ["application/json"])
@SecurityRequirement(name = "managementBasic")
@ApiResponses(value = [
    ApiResponse(responseCode = "400", description = "Validation error", content = [Content(schema = Schema(implementation = ProblemDetail::class))]),
    ApiResponse(responseCode = "401", description = "Missing or invalid credentials", content = [Content(schema = Schema(implementation = ProblemDetail::class))]),
    ApiResponse(responseCode = "403", description = "Insufficient privileges", content = [Content(schema = Schema(implementation = ProblemDetail::class))]),
    ApiResponse(responseCode = "404", description = "Resource not found", content = [Content(schema = Schema(implementation = ProblemDetail::class))]),
    ApiResponse(responseCode = "409", description = "Resource conflict", content = [Content(schema = Schema(implementation = ProblemDetail::class))]),
])
class ManagementController(
    private val serviceUseCase: ServiceUseCase,
    private val routeUseCase: RouteUseCase,
    private val keyUseCase: KeyUseCase,
    private val logUseCase: LogUseCase,
    private val metricsUseCase: MetricsUseCase,
    private val healthUseCase: HealthUseCase,
) {
    @GetMapping("/csrf")
    fun csrf(@RequestAttribute(name = "_csrf") token: CsrfToken) =
        mapOf("headerName" to token.headerName, "token" to token.token)

    @GetMapping("/services")
    fun services() = serviceUseCase.list()

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    fun createService(@Valid @RequestBody input: ServiceInput) = serviceUseCase.create(input)

    @GetMapping("/services/{id}")
    fun service(@PathVariable id: UUID) = serviceUseCase.get(id)

    @PutMapping("/services/{id}")
    fun updateService(@PathVariable id: UUID, @Valid @RequestBody input: ServiceInput) = serviceUseCase.update(id, input)

    @DeleteMapping("/services/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteService(@PathVariable id: UUID) = serviceUseCase.delete(id)

    @GetMapping("/routes")
    fun routes() = routeUseCase.list()

    @PostMapping("/routes")
    @ResponseStatus(HttpStatus.CREATED)
    fun createRoute(@Valid @RequestBody input: RouteInput) = routeUseCase.create(input)

    @GetMapping("/routes/{id}")
    fun route(@PathVariable id: UUID) = routeUseCase.get(id)

    @PutMapping("/routes/{id}")
    fun updateRoute(@PathVariable id: UUID, @Valid @RequestBody input: RouteInput) = routeUseCase.update(id, input)

    @DeleteMapping("/routes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteRoute(@PathVariable id: UUID) = routeUseCase.delete(id)

    @GetMapping("/keys")
    fun keys() = keyUseCase.list()

    @PostMapping("/keys")
    @ResponseStatus(HttpStatus.CREATED)
    fun createKey(@Valid @RequestBody input: KeyInput, response: HttpServletResponse): CreatedKeyView {
        response.setHeader("Cache-Control", "no-store")
        return keyUseCase.create(input)
    }

    @DeleteMapping("/keys/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun revokeKey(@PathVariable id: UUID) = keyUseCase.revoke(id)

    @GetMapping("/logs")
    fun logs(@RequestParam(defaultValue = "0") page: Int, @RequestParam(defaultValue = "20") size: Int,
             @RequestParam(required = false) routeId: UUID?, @RequestParam(required = false) statusCode: Int?,
             @RequestParam(required = false) from: Instant?, @RequestParam(required = false) to: Instant?,
             @RequestParam(required = false) requestId: String?, @RequestParam(required = false) method: String?) =
        logUseCase.get(page, size, routeId, statusCode, from, to, requestId, method)

    @GetMapping("/metrics")
    fun metrics(@RequestParam(required = false) from: Instant?, @RequestParam(required = false) to: Instant?,
                @RequestParam(defaultValue = "hour") bucket: String) = metricsUseCase.get(from, to, bucket)

    @GetMapping("/health")
    fun health() = healthUseCase.get()
}
