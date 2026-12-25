package com.apigatewaylite.backend.route.infrastructure

import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.transaction.support.TransactionSynchronizationManager

class AfterCommitRouteRefreshSchedulerTest {
    @Test
    fun `refresh runs only after transaction commit`() {
        val store = Mockito.mock(RouteSnapshotStore::class.java)
        val scheduler = AfterCommitRouteRefreshScheduler(store)
        TransactionSynchronizationManager.initSynchronization()
        try {
            scheduler.afterCommit()
            Mockito.verifyNoInteractions(store)
            TransactionSynchronizationManager.getSynchronizations().forEach { it.afterCommit() }
            Mockito.verify(store).refresh()
        } finally {
            TransactionSynchronizationManager.clearSynchronization()
        }
    }
}
