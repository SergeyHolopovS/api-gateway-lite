package com.apigatewaylite.backend.route.infrastructure

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ClassPathResource
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.redis.core.script.DefaultRedisScript
import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.util.UUID

@Component
class FixedWindowRateLimiter(
    private val redis: StringRedisTemplate,
    @param:Value("\${gateway.rate-limit.window-seconds:60}") private val windowSeconds: Long,
) {
    private val script = DefaultRedisScript<Long>().apply {
        setLocation(ClassPathResource("redis/fixed-window.lua"))
        resultType = Long::class.javaObjectType
    }

    init {
        require(windowSeconds > 0) { "Rate limit window must be positive" }
    }

    /** Returns zero when allowed, or the number of seconds until a new window. */
    fun retryAfter(routeId: UUID, identity: String, limit: Int): Long {
        val digest = MessageDigest.getInstance("SHA-256").digest(identity.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val key = "gateway:rate:$routeId:$digest"
        return requireNotNull(redis.execute(script, listOf(key), limit.toString(), windowSeconds.toString())) {
            "Redis returned no rate limit result"
        }
    }
}
