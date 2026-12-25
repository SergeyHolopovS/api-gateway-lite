package com.apigatewaylite.backend.route.infrastructure

import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

@Component
class RouteSnapshotStore(private val builder: RouteSnapshotBuilder) {
    private val current = AtomicReference<RouteSnapshot?>()
    private val refreshLock = ReentrantLock()
    private val log = LoggerFactory.getLogger(javaClass)

    fun current(): RouteSnapshot? = current.get()

    fun refresh() = refreshLock.withLock {
        val next = builder.build()
        current.set(next)
        log.info("Published gateway route snapshot built at {}", next.builtAt)
    }

    @PostConstruct
    fun loadOnStartup() = refresh()

    @Scheduled(fixedDelayString = "\${gateway.routes.refresh-interval-ms:30000}")
    fun poll() {
        try {
            refresh()
        } catch (ex: Exception) {
            log.error("Could not refresh gateway routes; previous snapshot remains active", ex)
        }
    }
}
