package com.apigatewaylite.backend.route.infrastructure

import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse
import java.time.Instant

data class RouteSnapshot(
    val router: RouterFunction<ServerResponse>,
    val builtAt: Instant,
)
