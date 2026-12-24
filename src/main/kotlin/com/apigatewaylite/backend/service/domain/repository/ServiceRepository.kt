package com.apigatewaylite.backend.service.domain.repository

import com.apigatewaylite.backend.service.domain.model.Service
import java.util.UUID

interface ServiceRepository {

    fun create(service: Service): Service

    fun delete(id: UUID)

}