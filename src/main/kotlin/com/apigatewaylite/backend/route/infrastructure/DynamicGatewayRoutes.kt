package com.apigatewaylite.backend.route.infrastructure

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.web.servlet.function.RouterFunction
import org.springframework.web.servlet.function.ServerResponse
import java.util.Optional

@Configuration
@EnableScheduling
class DynamicGatewayRoutes {
    @Bean
    fun gatewayRoutes(store: RouteSnapshotStore): RouterFunction<ServerResponse> = RouterFunction { request ->
        store.current()?.router?.route(request) ?: Optional.empty()
    }
}
