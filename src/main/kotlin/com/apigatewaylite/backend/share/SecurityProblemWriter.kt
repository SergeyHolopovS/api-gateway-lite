package com.apigatewaylite.backend.share

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus

object SecurityProblemWriter {
    fun write(request: HttpServletRequest, response: HttpServletResponse, status: Int, title: String,
              basicChallenge: Boolean = true) {
        response.status = status
        response.contentType = "application/problem+json"
        if (basicChallenge && status == HttpStatus.UNAUTHORIZED.value())
            response.setHeader("WWW-Authenticate", "Basic realm=management")
        response.writer.write("""{"type":"about:blank","title":"$title","status":$status,"requestId":"${request.getAttribute("requestId")}"}""")
    }
}
