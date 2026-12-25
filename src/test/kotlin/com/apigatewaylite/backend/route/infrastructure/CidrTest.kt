package com.apigatewaylite.backend.route.infrastructure

import org.junit.jupiter.api.Test
import java.net.InetAddress
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CidrTest {
    @Test
    fun `matches only addresses inside the configured network`() {
        val range = Cidr("10.20.0.0/16")
        assertTrue(range.contains(InetAddress.getByName("10.20.1.5")))
        assertFalse(range.contains(InetAddress.getByName("10.21.1.5")))
        assertFalse(range.contains(InetAddress.getByName("::1")))
    }
}
