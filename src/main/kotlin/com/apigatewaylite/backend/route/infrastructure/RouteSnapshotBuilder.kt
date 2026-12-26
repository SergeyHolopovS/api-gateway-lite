package com.apigatewaylite.backend.route.infrastructure

import com.apigatewaylite.backend.management.domain.repository.ManagementRouteRepository
import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.route.domain.model.Route
import com.apigatewaylite.backend.route.infrastructure.RouteSnapshot
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.servlet.function.RequestPredicates
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.RouterFunctions
import org.springframework.web.servlet.function.ServerResponse
import java.net.URI
import java.time.Instant
import java.util.Optional

@Component
class RouteSnapshotBuilder(
    private val routes: ManagementRouteRepository,
    private val services: ManagementServiceRepository,
    private val upstreams: TrustedUpstreams,
    private val circuitBreakers: UpstreamCircuitBreakers
) {

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRES_NEW)
    fun build(): RouteSnapshot {
        val servicesById = services.list().associateBy { it.id }

        val activeRoutes = routes.list()
            .filter { route ->
                route.enabled && servicesById[route.serviceId]?.let {
                    it.enabled && upstreams.isTrusted(it.baseUrl)
                } == true
            }
            // Более конкретные пути проверяются раньше wildcard-путей.
            .sortedWith(
                compareBy<Route> { it.path.endsWith("/**") }
                    .thenByDescending { it.path.length }
                    .thenBy { it.id }
            )

        val combined = RouterFunctions.route()

        for (route in activeRoutes) {
            val service = requireNotNull(servicesById[route.serviceId])

            val gatewayRoute = GatewayRouterFunctions.route(route.id.toString())
            for (method in route.methods) {
                val predicate = RequestPredicates.path(route.path)
                    .and(RequestPredicates.method(HttpMethod.valueOf(method.name)))

                gatewayRoute.route(predicate, HandlerFunctions.http())
            }

            gatewayRoute.before(BeforeFilterFunctions.uri(URI.create(service.baseUrl)))
            val breaker = circuitBreakers.forService(service.id)
            gatewayRoute.filter { request, next -> breaker.executeSupplier { next.handle(request) } }
            if (route.stripPrefix) {
                val prefix = route.path.removeSuffix("/**")
                val segments = prefix.split('/').count { it.isNotEmpty() }
                gatewayRoute.before(BeforeFilterFunctions.stripPrefix(segments))
            }
            combined.add(gatewayRoute.build())
        }

        val router: RouterFunction<ServerResponse> =
            if (activeRoutes.isEmpty()) {
                RouterFunction { Optional.empty() }
            } else {
                combined.build()
            }

        return RouteSnapshot(router, Instant.now(), activeRoutes)
    }

}
