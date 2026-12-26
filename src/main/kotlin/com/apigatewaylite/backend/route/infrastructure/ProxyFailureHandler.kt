package com.apigatewaylite.backend.route.infrastructure

import jakarta.servlet.http.HttpServletResponse
import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.client.ResourceAccessException
import java.io.UncheckedIOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeoutException

@ControllerAdvice
class ProxyFailureHandler {
    @ExceptionHandler(CallNotPermittedException::class)
    fun circuitOpen(response: HttpServletResponse) {
        response.sendError(503, "Upstream circuit is open")
    }
    @ExceptionHandler(ResourceAccessException::class, UncheckedIOException::class)
    fun upstreamFailure(error: Exception, response: HttpServletResponse) {
        val timedOut = generateSequence(error as Throwable?) { it.cause }
            .any { it is SocketTimeoutException || it is TimeoutException }
        response.sendError(if (timedOut) 504 else 502)
    }
}
