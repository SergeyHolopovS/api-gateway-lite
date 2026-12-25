package com.apigatewaylite.backend.route.infrastructure

import com.apigatewaylite.backend.route.infrastructure.RouteSnapshotBuilder
import com.apigatewaylite.backend.route.infrastructure.RouteSnapshot
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse
import java.time.Instant
import java.util.Optional
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class RouteSnapshotStoreTest {
    @Test
    fun `failed rebuild keeps the published snapshot`() {
        val builder = Mockito.mock(RouteSnapshotBuilder::class.java)
        val emptyRouter = RouterFunction<ServerResponse> { Optional.empty() }
        val first = RouteSnapshot(emptyRouter, Instant.parse("2025-01-01T00:00:00Z"))
        Mockito.`when`(builder.build()).thenReturn(first).thenThrow(IllegalStateException("database unavailable"))
        val store = RouteSnapshotStore(builder)

        store.refresh()
        assertSame(first, store.current())
        assertFailsWith<IllegalStateException> { store.refresh() }
        assertSame(first, store.current())
    }
}
