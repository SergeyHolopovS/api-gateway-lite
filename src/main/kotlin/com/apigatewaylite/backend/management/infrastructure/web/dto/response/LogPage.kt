package com.apigatewaylite.backend.management.infrastructure.web.dto.response

import jakarta.validation.constraints.*

data class LogPage(val items: List<LogView>, val page: Int, val size: Int,
                   val totalElements: Long, val totalPages: Int)
