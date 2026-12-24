package com.apigatewaylite.backend.share

class ManagementFailure(val status: Int, override val message: String) : RuntimeException(message)
