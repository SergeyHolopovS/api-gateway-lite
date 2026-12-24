package com.apigatewaylite.backend.requestlog.infrastructure.persistence.mapper

import com.apigatewaylite.backend.requestlog.domain.model.RequestLog
import com.apigatewaylite.backend.requestlog.infrastructure.persistence.entity.RequestLogJpaEntity
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
interface RequestLogMapper {
    fun toJpaEntity(source: RequestLog): RequestLogJpaEntity
    fun toDomain(source: RequestLogJpaEntity): RequestLog
}
