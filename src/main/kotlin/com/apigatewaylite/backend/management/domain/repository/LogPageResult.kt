package com.apigatewaylite.backend.management.domain.repository

import com.apigatewaylite.backend.requestlog.domain.model.RequestLog

data class LogPageResult(val items: List<RequestLog>, val totalElements: Long, val totalPages: Int)
