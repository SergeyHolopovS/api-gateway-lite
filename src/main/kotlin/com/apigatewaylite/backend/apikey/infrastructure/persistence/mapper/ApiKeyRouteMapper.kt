package com.apigatewaylite.backend.apikey.infrastructure.persistence.mapper

import com.apigatewaylite.backend.apikey.domain.model.ApiKeyRoute
import com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.ApiKeyRouteJpaEntity
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
interface ApiKeyRouteMapper {
    @Mapping(
        target = "id",
        expression = "java(new com.apigatewaylite.backend.apikey.infrastructure.persistence.entity.ApiKeyRouteId(source.getApiKeyId(), source.getRouteId()))",
    )
    fun toJpaEntity(source: ApiKeyRoute): ApiKeyRouteJpaEntity

    @Mapping(target = "apiKeyId", source = "id.apiKeyId")
    @Mapping(target = "routeId", source = "id.routeId")
    fun toDomain(source: ApiKeyRouteJpaEntity): ApiKeyRoute
}
