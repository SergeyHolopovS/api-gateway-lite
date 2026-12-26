package com.apigatewaylite.backend.route.infrastructure

import com.apigatewaylite.backend.route.domain.model.Route
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse
import java.time.Instant

data class RouteSnapshot(
    val router: RouterFunction<ServerResponse>,
    val builtAt: Instant,
    val activeRoutes: List<Route> = emptyList(),
)
