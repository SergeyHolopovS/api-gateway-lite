package com.apigatewaylite.backend.management.infrastructure.security

import com.apigatewaylite.backend.share.SecurityProblemWriter
import com.apigatewaylite.backend.requestlog.infrastructure.RequestLogRecorder
import com.apigatewaylite.backend.route.infrastructure.RouteSnapshotStore
import com.apigatewaylite.backend.route.infrastructure.match
import io.micrometer.core.instrument.MeterRegistry
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType
import io.swagger.v3.oas.annotations.security.SecurityScheme
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import org.springframework.web.filter.OncePerRequestFilter
import java.net.InetAddress
import java.util.UUID
import java.util.concurrent.TimeUnit

@Configuration
@SecurityScheme(name = "managementBasic", type = SecuritySchemeType.HTTP, scheme = "basic")
class ManagementSecurity {
    @Bean
    fun admins(@Value("\${ADMIN_USERNAME:}") username: String,
               @Value("\${ADMIN_PASSWORD:}") password: String): UserDetailsService {
        require(username.isNotBlank() && password.isNotBlank()) { "ADMIN_USERNAME and ADMIN_PASSWORD are required" }
        val encoder = BCryptPasswordEncoder()
        return InMemoryUserDetailsManager(User.withUsername(username)
            .password("{bcrypt}${encoder.encode(password)}").roles("ADMIN").build())
    }

    @Bean
    @Order(1)
    fun managementChain(http: HttpSecurity,
                        @Value("\${gateway.management.allowed-origins:}") origins: String): SecurityFilterChain {
        val allowedOrigins = origins.split(',').map(String::trim).filter(String::isNotEmpty)
        require(allowedOrigins.all { it.startsWith("https://") || it.startsWith("http://localhost:") ||
            it.startsWith("http://127.0.0.1:") }) { "Management CORS origins must use HTTPS or localhost HTTP" }
        val cors = CorsConfiguration().apply {
            this.allowedOrigins = allowedOrigins
            allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS")
            allowedHeaders = listOf("Authorization", "Content-Type", "X-CSRF-TOKEN")
            allowCredentials = true
        }
        val corsSource = UrlBasedCorsConfigurationSource().apply { registerCorsConfiguration("/**", cors) }
        return http
            .securityMatcher("/management/**", "/actuator/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
            .cors { it.configurationSource(corsSource) }
            .csrf { it.csrfTokenRepository(HttpSessionCsrfTokenRepository()) }
            .addFilterBefore(httpsOrLoopbackFilter(), BasicAuthenticationFilter::class.java)
            .authorizeHttpRequests { it.anyRequest().hasRole("ADMIN") }
            .httpBasic(Customizer.withDefaults())
            .exceptionHandling {
                it.authenticationEntryPoint { request, response, _ -> SecurityProblemWriter.write(request, response, 401, "Unauthorized") }
                it.accessDeniedHandler { request, response, _ -> SecurityProblemWriter.write(request, response, 403, "Forbidden") }
            }
            .build()
    }

    private fun httpsOrLoopbackFilter() = object : OncePerRequestFilter() {
        override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
            val loopback = InetAddress.getByName(request.remoteAddr).isLoopbackAddress
            if (!request.isSecure && !loopback) {
                SecurityProblemWriter.write(request, response, 403, "HTTPS required")
                return
            }
            chain.doFilter(request, response)
        }
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun requestIdFilter(store: RouteSnapshotStore, recorder: RequestLogRecorder, meters: MeterRegistry) = object : OncePerRequestFilter() {
        override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
            val id = UUID.randomUUID().toString()
            request.setAttribute("requestId", id)
            response.setHeader("X-Request-Id", id)
            val path = request.requestURI.removePrefix(request.contextPath)
            val gatewayRequest = listOf("/management", "/actuator", "/swagger-ui", "/v3/api-docs")
                .none { path == it || path.startsWith("$it/") } && path != "/swagger-ui.html"
            val route = if (gatewayRequest) store.match(request) else null
            val started = System.nanoTime()
            var failed = false
            try {
                chain.doFilter(request, response)
            } catch (error: Throwable) {
                failed = true
                throw error
            } finally {
                if (gatewayRequest) {
                    val elapsedNanos = (System.nanoTime() - started).coerceAtLeast(0)
                    val status = if (failed && response.status < 400) 500 else response.status
                    recorder.record(id, request.method, route, status, elapsedNanos / 1_000_000)
                    meters.timer("gateway.requests", "method", request.method.takeIf { it.matches(Regex("[A-Z]{1,32}")) } ?: "OTHER",
                        "status", status.toString(), "outcome", if (status in 200..399) "success" else "failure")
                        .record(elapsedNanos, TimeUnit.NANOSECONDS)
                }
            }
        }
    }
}
