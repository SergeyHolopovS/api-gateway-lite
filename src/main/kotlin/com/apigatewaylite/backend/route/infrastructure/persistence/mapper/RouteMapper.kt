package com.apigatewaylite.backend.route.infrastructure.persistence.mapper

import com.apigatewaylite.backend.route.domain.model.Route
import com.apigatewaylite.backend.route.infrastructure.persistence.entity.RouteJpaEntity
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
interface RouteMapper {
    fun toJpaEntity(source: Route): RouteJpaEntity
    fun toDomain(source: RouteJpaEntity): Route
}
