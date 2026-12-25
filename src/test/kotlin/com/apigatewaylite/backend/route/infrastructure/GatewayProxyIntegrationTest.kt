package com.apigatewaylite.backend.route.infrastructure

import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.net.InetSocketAddress
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.UUID
import kotlin.test.assertEquals

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = ["ADMIN_USERNAME=admin", "ADMIN_PASSWORD=testpass", "spring.jpa.hibernate.ddl-auto=validate", "gateway.proxy.allowed-cidrs=127.0.0.0/8"])
class GatewayProxyIntegrationTest(@Value("\${local.server.port}") private val port: Int) {
    private val client = HttpClient.newHttpClient()
    private lateinit var upstream: HttpServer
    private val credentials = "Basic " + Base64.getEncoder().encodeToString("admin:testpass".toByteArray())

    companion object {
        @Container @JvmField
        val postgres = PostgreSQLContainer<Nothing>("postgres:17-alpine")

        @DynamicPropertySource @JvmStatic
        fun database(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl)
            registry.add("spring.datasource.username", postgres::getUsername)
            registry.add("spring.datasource.password", postgres::getPassword)
        }
    }

    @BeforeEach
    fun startUpstream() {
        upstream = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        upstream.createContext("/") { exchange ->
            val body = exchange.requestBody.readAllBytes().toString(StandardCharsets.UTF_8)
            val reply = "${exchange.requestMethod}|${exchange.requestURI.rawPath}|${exchange.requestURI.rawQuery}|$body"
                .toByteArray(StandardCharsets.UTF_8)
            exchange.responseHeaders.add("X-Upstream", "yes")
            exchange.sendResponseHeaders(207, reply.size.toLong())
            exchange.responseBody.use { it.write(reply) }
        }
        upstream.start()
    }

    @AfterEach
    fun stopUpstream() = upstream.stop(0)

    @Test
    fun `proxy preserves request and response and applies route changes without restart`() {
        val service = management("POST", "/management/services",
            """{"name":"echo-${UUID.randomUUID()}","baseUrl":"http://127.0.0.1:${upstream.address.port}","enabled":true}""")
        assertEquals(201, service.statusCode())
        val serviceId = id(service.body())

        val routeBody = { strip: Boolean ->
            """{"serviceId":"$serviceId","path":"/api/echo/**","methods":["POST"],"stripPrefix":$strip,"authRequired":false,"rateLimit":null,"enabled":true}"""
        }
        val created = management("POST", "/management/routes", routeBody(true))
        assertEquals(201, created.statusCode())
        val routeId = id(created.body())

        val first = send("POST", "/api/echo/hello?x=1&x=2", "payload")
        assertEquals(207, first.statusCode())
        assertEquals("POST|/hello|x=1&x=2|payload", first.body())
        assertEquals("yes", first.headers().firstValue("X-Upstream").orElse(null))
        assertEquals(404, send("GET", "/unknown").statusCode())

        assertEquals(200, management("PUT", "/management/routes/$routeId", routeBody(false)).statusCode())
        val updated = send("POST", "/api/echo/hello?x=1", "again")
        assertEquals(207, updated.statusCode())
        assertEquals("POST|/api/echo/hello|x=1|again", updated.body())

        assertEquals(204, management("DELETE", "/management/routes/$routeId").statusCode())
        assertEquals(404, send("POST", "/api/echo/hello", "gone").statusCode())
    }

    private fun management(method: String, path: String, body: String? = null): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI("http://127.0.0.1:$port$path"))
            .header("Authorization", credentials)
        if (body != null) builder.header("Content-Type", "application/json")
        return client.send(builder.method(method, body?.let(HttpRequest.BodyPublishers::ofString)
            ?: HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun send(method: String, path: String, body: String? = null): HttpResponse<String> {
        val builder = HttpRequest.newBuilder(URI("http://127.0.0.1:$port$path"))
        if (body != null) builder.header("Content-Type", "text/plain")
        return client.send(builder.method(method, body?.let(HttpRequest.BodyPublishers::ofString)
            ?: HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString())
    }

    private fun id(json: String) = Regex(""""id"\s*:\s*"([^"]+)"""").find(json)!!.groupValues[1]
}
