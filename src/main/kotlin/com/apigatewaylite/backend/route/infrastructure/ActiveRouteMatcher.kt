package com.apigatewaylite.backend.route.infrastructure

import com.apigatewaylite.backend.route.domain.model.Route
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.server.PathContainer
import org.springframework.web.util.pattern.PathPatternParser

internal fun RouteSnapshotStore.match(request: HttpServletRequest): Route? {
    val path = PathContainer.parsePath(request.requestURI.removePrefix(request.contextPath))
    return current()?.activeRoutes?.firstOrNull { route ->
        route.methods.any { it.name == request.method } &&
            PathPatternParser.defaultInstance.parse(route.path).matches(path)
    }
}
