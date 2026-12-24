package com.apigatewaylite.backend.share

import com.apigatewaylite.backend.management.infrastructure.web.ManagementController
import jakarta.servlet.http.HttpServletRequest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.server.ResponseStatusException

@RestControllerAdvice(basePackageClasses = [ManagementController::class])
class ManagementErrors {
    @ExceptionHandler(ManagementFailure::class)
    fun management(ex: ManagementFailure, request: HttpServletRequest) = problem(ex.status, ex.message, request)

    @ExceptionHandler(ResponseStatusException::class)
    fun status(ex: ResponseStatusException, request: HttpServletRequest) = problem(ex.statusCode.value(), ex.reason, request)

    @ExceptionHandler(MethodArgumentNotValidException::class, HttpMessageNotReadableException::class,
        MethodArgumentTypeMismatchException::class, IllegalArgumentException::class)
    fun validation(ex: Exception, request: HttpServletRequest) = problem(400, "Invalid request", request)

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun conflict(ex: DataIntegrityViolationException, request: HttpServletRequest) = problem(409, "Resource conflict", request)

    private fun problem(status: Int, detail: String?, request: HttpServletRequest): ResponseEntity<ProblemDetail> {
        val body = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(status), detail ?: "Request failed")
        body.setProperty("requestId", request.getAttribute("requestId"))
        return ResponseEntity.status(status).body(body)
    }
}
