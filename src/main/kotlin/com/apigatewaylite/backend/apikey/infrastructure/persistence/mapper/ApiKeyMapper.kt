package com.apigatewaylite.backend.apikey.infrastructure.persistence.mapper

import com.apigatewaylite.backend.apikey.domain.model.ApiKey
import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.ApiKeyJpaEntity
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
interface ApiKeyMapper {
    fun toJpaEntity(source: ApiKey): ApiKeyJpaEntity
    fun toDomain(source: ApiKeyJpaEntity): ApiKey
}
