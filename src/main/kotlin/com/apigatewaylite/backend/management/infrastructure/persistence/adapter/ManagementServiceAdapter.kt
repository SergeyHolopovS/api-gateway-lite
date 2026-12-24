package com.apigatewaylite.backend.management.infrastructure.persistence.adapter

import com.apigatewaylite.backend.management.domain.repository.ManagementServiceRepository
import com.apigatewaylite.backend.management.infrastructure.persistence.ManagedServices
import com.apigatewaylite.backend.service.domain.model.Service
import com.apigatewaylite.backend.service.infrastructure.persistence.entity.ServiceJpaEntity
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ManagementServiceAdapter(private val jpa: ManagedServices) : ManagementServiceRepository {
    override fun list() = jpa.findAll(Sort.by("name")).map { it.domain() }
    override fun find(id: UUID) = jpa.findById(id).orElse(null)?.domain()
    override fun save(service: Service) = jpa.save(ServiceJpaEntity(service.id, service.name, service.baseUrl,
        service.description, service.enabled, service.createdAt, service.updatedAt)).domain()
    override fun delete(id: UUID) = jpa.deleteById(id)
    override fun existsByName(name: String) = jpa.existsByName(name)
    override fun exists(id: UUID) = jpa.existsById(id)
    override fun countEnabled() = jpa.countByEnabledTrue()
    override fun count() = jpa.count()
    private fun ServiceJpaEntity.domain() = Service(id, name, baseUrl, enabled, description, createdAt, updatedAt)
}
