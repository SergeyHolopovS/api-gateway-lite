package com.apigatewaylite.backend.management.application.usecase

import com.apigatewaylite.backend.management.domain.repository.ManagementKeyRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.web.dto.request.RouteInput
import com.apigatewaylite.backend.route.domain.model.HttpMethod
import com.apigatewaylite.backend.route.domain.model.Route
import com.apigatewaylite.backend.route.domain.repository.RouteRefreshScheduler
import com.apigatewaylite.backend.share.ManagementFailure
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RouteUseCaseTest {
    private val routes = InMemoryManagementRouteRepository()
    private val services = Mockito.mock(ManagementServiceRepository::class.java)
    private val keys = Mockito.mock(ManagementKeyRepository::class.java)
    private val refresh = Mockito.mock(RouteRefreshScheduler::class.java)
    private val useCase = RouteUseCase(routes, services, keys, refresh)
    private val serviceId = UUID.randomUUID()

    private fun input() = RouteInput(serviceId, "/api/users/**", setOf(HttpMethod.GET), true, true, 100, true)

    @Test
    fun `create persists route with generated id and timestamps`() {
        Mockito.`when`(services.exists(serviceId)).thenReturn(true)

        val result = useCase.create(input())

        assertTrue(routes.exists(result.id))
        assertEquals(serviceId, result.serviceId)
        assertEquals("/api/users/**", result.path)
        assertEquals(setOf(HttpMethod.GET), result.methods)
        assertEquals(result.createdAt, result.updatedAt)
    }

    @Test
    fun `update replaces editable fields and preserves creation time`() {
        val id = UUID.randomUUID()
        val created = Instant.parse("2025-01-01T00:00:00Z")
        routes.save(Route(id, serviceId, "/old", setOf(HttpMethod.POST), false, false,
            null, false, created, created))
        Mockito.`when`(services.exists(serviceId)).thenReturn(true)

        val result = useCase.update(id, input())

        assertEquals(id, result.id)
        assertEquals(created, result.createdAt)
        assertNotEquals(created, result.updatedAt)
        assertEquals(true, result.stripPrefix)
        assertEquals(true, result.authRequired)
        assertEquals(100, result.rateLimit)
        assertEquals(true, result.enabled)
        assertEquals(setOf(HttpMethod.GET), routes.find(id)?.methods)
    }

    @Test
    fun `create rejects overlapping method on same path`() {
        val now = Instant.now()
        routes.save(Route(UUID.randomUUID(), serviceId, "/api/users/**", setOf(HttpMethod.GET),
            false, false, null, true, now, now))
        Mockito.`when`(services.exists(serviceId)).thenReturn(true)

        val error = assertFailsWith<ManagementFailure> { useCase.create(input()) }

        assertEquals(409, error.status)
        assertEquals(1, routes.list().size)
    }

    @Test
    fun `delete rejects route used by an api key`() {
        val id = UUID.randomUUID()
        val now = Instant.now()
        routes.save(Route(id, serviceId, "/api/users/**", setOf(HttpMethod.GET),
            true, true, 100, true, now, now))
        Mockito.`when`(keys.hasRoute(id)).thenReturn(true)

        val error = assertFailsWith<ManagementFailure> { useCase.delete(id) }

        assertEquals(409, error.status)
        assertTrue(routes.exists(id))
    }

    @Test
    fun `delete removes unassigned route`() {
        val id = UUID.randomUUID()
        val now = Instant.now()
        routes.save(Route(id, serviceId, "/api/users/**", setOf(HttpMethod.GET),
            true, true, 100, true, now, now))

        useCase.delete(id)

        assertFalse(routes.exists(id))
    }

    @Test
    fun `get missing route returns not found`() {
        val error = assertFailsWith<ManagementFailure> { useCase.get(UUID.randomUUID()) }
        assertEquals(404, error.status)
    }
}
