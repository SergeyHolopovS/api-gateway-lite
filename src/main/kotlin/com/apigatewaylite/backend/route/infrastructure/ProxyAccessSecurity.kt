package com.apigatewaylite.backend.route.infrastructure

import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedKeyRoutes
import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedKeys
import com.apigatewaylite.backend.share.SecurityProblemWriter
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.http.server.PathContainer
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.util.pattern.PathPatternParser
import java.security.MessageDigest
import java.time.Instant

@Configuration
class ProxyAccessSecurity {
    @Bean
    @Order(2)
    fun proxyChain(http: HttpSecurity, store: RouteSnapshotStore, keys: ManagedKeys,
                   keyRoutes: ManagedKeyRoutes, rateLimiter: FixedWindowRateLimiter): SecurityFilterChain = http
        .csrf { it.disable() }
        .cors { it.disable() }
        .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
        .httpBasic { it.disable() }
        .formLogin { it.disable() }
        .addFilterBefore(apiKeyFilter(store, keys, keyRoutes, rateLimiter), AnonymousAuthenticationFilter::class.java)
        .authorizeHttpRequests { it.anyRequest().permitAll() }
        .exceptionHandling {
            it.authenticationEntryPoint { request, response, _ ->
                SecurityProblemWriter.write(request, response, 401, "Unauthorized", basicChallenge = false)
            }
            it.accessDeniedHandler { request, response, _ ->
                SecurityProblemWriter.write(request, response, 403, "Forbidden", basicChallenge = false)
            }
        }
        .build()

    private fun apiKeyFilter(store: RouteSnapshotStore, keys: ManagedKeys, keyRoutes: ManagedKeyRoutes,
                             rateLimiter: FixedWindowRateLimiter) =
        object : OncePerRequestFilter() {
            override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
                val path = PathContainer.parsePath(request.requestURI.removePrefix(request.contextPath))
                val route = store.current()?.activeRoutes?.firstOrNull {
                    request.method in it.methods.map { method -> method.name } &&
                        PathPatternParser.defaultInstance.parse(it.path).matches(path)
                }
                if (route == null) {
                    chain.doFilter(request, response)
                    return
                }
                var identity = "ip:${request.remoteAddr}"
                if (route.authRequired) {
                    val secret = request.getHeader("X-Api-Key")
                    if (secret.isNullOrBlank()) {
                        SecurityProblemWriter.write(request, response, 401, "Unauthorized", basicChallenge = false)
                        return
                    }
                    val hash = MessageDigest.getInstance("SHA-256").digest(secret.toByteArray(Charsets.UTF_8))
                        .joinToString("") { "%02x".format(it) }
                    val key = keys.findByKeyHash(hash)
                    if (key == null || !key.active || key.expiresAt?.isAfter(Instant.now()) == false) {
                        SecurityProblemWriter.write(request, response, 401, "Unauthorized", basicChallenge = false)
                        return
                    }
                    if (!keyRoutes.existsByIdApiKeyIdAndIdRouteId(key.id, route.id)) {
                        SecurityProblemWriter.write(request, response, 403, "Forbidden", basicChallenge = false)
                        return
                    }
                    identity = "key:${key.id}"
                    SecurityContextHolder.getContext().authentication =
                        UsernamePasswordAuthenticationToken(key.id.toString(), null, emptyList())
                }
                route.rateLimit?.let { limit ->
                    val retryAfter = try {
                        rateLimiter.retryAfter(route.id, identity, limit)
                    } catch (_: RuntimeException) {
                        SecurityProblemWriter.write(request, response, 503, "Rate limiter unavailable", basicChallenge = false)
                        return
                    }
                    if (retryAfter > 0) {
                        response.setHeader("Retry-After", retryAfter.toString())
                        SecurityProblemWriter.write(request, response, 429, "Too Many Requests", basicChallenge = false)
                        return
                    }
                }
                chain.doFilter(request, response)
            }
        }
}
