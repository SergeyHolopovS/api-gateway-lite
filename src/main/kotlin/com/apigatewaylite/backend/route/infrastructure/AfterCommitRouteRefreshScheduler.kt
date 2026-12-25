package com.apigatewaylite.backend.route.infrastructure

import com.apigatewaylite.backend.route.domain.repository.RouteRefreshScheduler
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionSynchronization
import org.springframework.transaction.support.TransactionSynchronizationManager

@Component
class AfterCommitRouteRefreshScheduler(private val store: RouteSnapshotStore) : RouteRefreshScheduler {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun afterCommit() {
        check(TransactionSynchronizationManager.isSynchronizationActive()) { "Route change requires a transaction" }
        TransactionSynchronizationManager.registerSynchronization(object : TransactionSynchronization {
            override fun afterCommit() {
                try {
                    store.refresh()
                } catch (ex: Exception) {
                    log.error("Could not refresh gateway routes after commit; scheduled reload will retry", ex)
                }
            }
        })
    }
}
