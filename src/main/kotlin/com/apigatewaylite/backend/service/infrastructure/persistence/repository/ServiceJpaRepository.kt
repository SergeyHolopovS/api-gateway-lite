package com.apigatewaylite.backend.service.infrastructure.persistence.repository

import com.apigatewaylite.backend.service.infrastructure.persistence.entity.ServiceJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ServiceJpaRepository : JpaRepository<ServiceJpaEntity, UUID> {
}