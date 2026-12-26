package com.apigatewaylite.backend.route.infrastructure

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.net.InetAddress
import java.net.URI

@Component
class TrustedUpstreams(@Value("\${gateway.proxy.allowed-cidrs:}") cidrs: String) {
    private val ranges = cidrs.split(',').map(String::trim).filter(String::isNotEmpty).map(::Cidr)

    fun allows(addresses: Array<InetAddress>): Boolean =
        addresses.isNotEmpty() && addresses.all { address -> ranges.any { it.contains(address) } }

    fun isTrusted(baseUrl: String): Boolean {
        val uri = try { URI(baseUrl) } catch (_: Exception) { return false }
        if (uri.scheme !in setOf("http", "https") || uri.host == null || uri.userInfo != null ||
            uri.query != null || uri.fragment != null || (uri.path.isNotEmpty() && uri.path != "/")) return false
        return try { allows(InetAddress.getAllByName(uri.host)) } catch (_: Exception) { false }
    }
}
