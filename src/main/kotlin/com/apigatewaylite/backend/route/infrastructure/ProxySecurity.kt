package com.apigatewaylite.backend.route.infrastructure

import jakarta.servlet.FilterChain
import jakarta.servlet.ReadListener
import jakarta.servlet.ServletInputStream
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletRequestWrapper
import jakarta.servlet.http.HttpServletResponse
import org.apache.hc.client5.http.DnsResolver
import org.apache.hc.client5.http.config.ConnectionConfig
import org.apache.hc.client5.http.config.RequestConfig
import org.apache.hc.client5.http.impl.classic.HttpClients
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder
import org.apache.hc.core5.util.Timeout
import org.springframework.beans.factory.annotation.Value
import org.springframework.cloud.gateway.server.mvc.config.GatewayMvcProperties
import org.springframework.cloud.gateway.server.mvc.filter.HttpHeadersFilter
import org.springframework.cloud.gateway.server.mvc.handler.ClientHttpRequestFactoryProxyExchange
import org.springframework.cloud.gateway.server.mvc.handler.ProxyExchange
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpHeaders
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory
import org.springframework.web.filter.OncePerRequestFilter
import org.springframework.web.servlet.function.ServerRequest
import org.springframework.web.servlet.function.ServerResponse
import java.io.ByteArrayInputStream
import java.net.InetAddress
import java.net.UnknownHostException

@Configuration
class ProxySecurity {
    @Bean
    fun proxyExchange(properties: GatewayMvcProperties,
        @Value("\${gateway.proxy.allowed-cidrs:}") cidrs: String,
        @Value("\${gateway.proxy.connect-timeout-ms:2000}") connectMs: Int,
        @Value("\${gateway.proxy.response-timeout-ms:10000}") responseMs: Int): ProxyExchange {
        require(connectMs > 0 && responseMs > 0)
        val ranges = cidrs.split(',').map(String::trim).filter(String::isNotEmpty).map(::Cidr)
        val resolver = object : DnsResolver {
            override fun resolve(host: String): Array<InetAddress> {
                val addresses = InetAddress.getAllByName(host)
                if (addresses.isEmpty() || addresses.any { address -> ranges.none { it.contains(address) } })
                    throw UnknownHostException("Upstream address is not allowed")
                return addresses
            }
            override fun resolveCanonicalHostname(host: String) = host
        }
        val manager = PoolingHttpClientConnectionManagerBuilder.create()
            .setDnsResolver(resolver)
            .setDefaultConnectionConfig(ConnectionConfig.custom().setConnectTimeout(Timeout.ofMilliseconds(connectMs.toLong())).build())
            .build()
        val client = HttpClients.custom().setConnectionManager(manager).disableRedirectHandling()
            .setDefaultRequestConfig(RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.ofMilliseconds(connectMs.toLong()))
                .setResponseTimeout(Timeout.ofMilliseconds(responseMs.toLong())).build()).build()
        return ClientHttpRequestFactoryProxyExchange(HttpComponentsClientHttpRequestFactory(client), properties)
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun sanitizeRequestHeaders() = HttpHeadersFilter.RequestHttpHeadersFilter { original: HttpHeaders, _: ServerRequest ->
        val headers = HttpHeaders()
        headers.putAll(original)
        val connectionTokens = original[HttpHeaders.CONNECTION].orEmpty().flatMap { it.split(',') }.map { it.trim() }
        (connectionTokens + listOf("Connection", "Keep-Alive", "Proxy-Authenticate", "Proxy-Authorization",
            "TE", "Trailer", "Transfer-Encoding", "Upgrade", "Forwarded", "X-Forwarded-For",
            "X-Forwarded-Host", "X-Forwarded-Proto", "X-Forwarded-Port", "X-Forwarded-Prefix",
            "X-Real-IP", "X-Gateway-Secret", "X-Api-Key", "Authorization", "Proxy-Connection")).forEach(headers::remove)
        headers.headerNames().filter { it.startsWith("X-Forwarded-", ignoreCase = true) }
            .toList().forEach(headers::remove)
        headers
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    fun sanitizeResponseHeaders() = HttpHeadersFilter.ResponseHttpHeadersFilter { original: HttpHeaders, _: ServerResponse ->
        val headers = HttpHeaders()
        headers.putAll(original)
        val tokens = original[HttpHeaders.CONNECTION].orEmpty().flatMap { it.split(',') }.map { it.trim() }
        (tokens + listOf("Connection", "Keep-Alive", "Proxy-Authenticate", "Proxy-Authorization",
            "TE", "Trailer", "Transfer-Encoding", "Upgrade", "Proxy-Connection", "X-Gateway-Secret"))
            .forEach(headers::remove)
        headers
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE + 1)
    fun requestSizeFilter(@Value("\${gateway.proxy.max-request-bytes:1048576}") maxBytes: Int) = object : OncePerRequestFilter() {
        override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
            require(maxBytes > 0)
            if (request.contentLengthLong > maxBytes) { response.sendError(413); return }
            val bytes = request.inputStream.readNBytes(maxBytes + 1)
            if (bytes.size > maxBytes) { response.sendError(413); return }
            val wrapped = object : HttpServletRequestWrapper(request) {
                override fun getContentLength() = bytes.size
                override fun getContentLengthLong() = bytes.size.toLong()
                override fun getInputStream(): ServletInputStream {
                    val input = ByteArrayInputStream(bytes)
                    return object : ServletInputStream() {
                        override fun read() = input.read()
                        override fun isFinished() = input.available() == 0
                        override fun isReady() = true
                        override fun setReadListener(listener: ReadListener?) {}
                    }
                }
            }
            chain.doFilter(wrapped, response)
        }
    }
}

internal class Cidr(value: String) {
    private val address: ByteArray
    private val bits: Int
    init {
        val parts = value.split('/')
        require(parts.size == 2)
        // CIDR configuration must be an IP literal, never a DNS name.
        require(parts[0].matches(Regex("[0-9.]+|[0-9a-fA-F:]+")))
        require(parts[0].contains('.') || parts[0].contains(':'))
        address = InetAddress.getByName(parts[0]).address
        bits = parts[1].toInt()
        require(bits in 0..address.size * 8)
    }
    fun contains(candidate: InetAddress): Boolean {
        val bytes = candidate.address
        if (bytes.size != address.size) return false
        return (0 until bits).all { bit ->
            val mask = 1 shl (7 - bit % 8)
            (bytes[bit / 8].toInt() and mask) == (address[bit / 8].toInt() and mask)
        }
    }
}
