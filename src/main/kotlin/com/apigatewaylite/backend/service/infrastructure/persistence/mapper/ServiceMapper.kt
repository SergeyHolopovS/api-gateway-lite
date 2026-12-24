package com.apigatewaylite.backend.service.infrastructure.persistence.mapper

import com.apigatewaylite.backend.service.domain.model.Service
import com.apigatewaylite.backend.service.infrastructure.persistence.entity.ServiceJpaEntity
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
interface ServiceMapper {
    fun toJpaEntity(source: Service): ServiceJpaEntity
    fun toDomain(source: ServiceJpaEntity): Service
}
