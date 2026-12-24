package com.apigatewaylite.backend.management.domain.repository

import com.apigatewaylite.backend.service.domain.model.Service
import java.util.UUID

interface ManagementServiceRepository {
    fun list(): List<Service>
    fun find(id: UUID): Service?
    fun save(service: Service): Service
    fun delete(id: UUID)
    fun existsByName(name: String): Boolean
    fun exists(id: UUID): Boolean
    fun countEnabled(): Long
    fun count(): Long
}
