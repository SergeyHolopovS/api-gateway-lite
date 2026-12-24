package com.apigatewaylite.backend.service.infrastructure.persistence.repository

import com.apigatewaylite.backend.service.domain.model.Service
import com.apigatewaylite.backend.service.domain.repository.ServiceRepository
import com.apigatewaylite.backend.service.infrastructure.persistence.mapper.ServiceMapper
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository
class ServiceRepositoryImpl(
    private val jpaRepository: ServiceJpaRepository,
    private val mapper: ServiceMapper,
) : ServiceRepository {

    @Transactional
    override fun create(service: Service): Service =
        mapper.toDomain(jpaRepository.save(mapper.toJpaEntity(service)))

    @Transactional
    override fun delete(id: UUID) {
        jpaRepository.deleteById(id)
    }
}
