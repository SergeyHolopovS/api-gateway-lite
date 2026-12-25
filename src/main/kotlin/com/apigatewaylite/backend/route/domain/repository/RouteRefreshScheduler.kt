package com.apigatewaylite.backend.route.domain.repository

interface RouteRefreshScheduler {
    fun afterCommit()
}
