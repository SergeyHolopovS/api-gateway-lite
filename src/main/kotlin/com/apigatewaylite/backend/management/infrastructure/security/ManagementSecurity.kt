package com.apigatewaylite.backend.management.infrastructure.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.provisioning.InMemoryUserDetailsManager
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.core.annotation.Order
import org.springframework.core.Ordered
import java.util.UUID
import com.apigatewaylite.backend.share.SecurityProblemWriter
import io.swagger.v3.oas.annotations.security.SecurityScheme
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType

@Configuration
@SecurityScheme(name = "managementBasic", type = SecuritySchemeType.HTTP, scheme = "basic")
class ManagementSecurity {
    @Bean
    fun admins(@Value("\${ADMIN_USERNAME:}") username: String,
               @Value("\${ADMIN_PASSWORD:}") password: String): UserDetailsService {
        require(username.isNotBlank() && password.isNotBlank()) { "ADMIN_USERNAME and ADMIN_PASSWORD are required" }
        return InMemoryUserDetailsManager(User.withUsername(username).password("{noop}$password").roles("ADMIN").build())
    }

    @Bean
    fun security(http: HttpSecurity): SecurityFilterChain = http
        .csrf { it.disable() }
        .authorizeHttpRequests { it.requestMatchers("/management/**").hasRole("ADMIN").anyRequest().permitAll() }
        .httpBasic(Customizer.withDefaults())
        .exceptionHandling {
            it.authenticationEntryPoint { request, response, _ -> SecurityProblemWriter.write(request, response, 401, "Unauthorized") }
            it.accessDeniedHandler { request, response, _ -> SecurityProblemWriter.write(request, response, 403, "Forbidden") }
        }
        .build()

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun requestIdFilter() = object : OncePerRequestFilter() {
        override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
            val id = UUID.randomUUID().toString()
            request.setAttribute("requestId", id)
            response.setHeader("X-Request-Id", id)
            chain.doFilter(request, response)
        }
    }

}
