package com.academico.gestion.auditoria.mapper;

import com.academico.gestion.auditoria.dto.AuditoriaResponse;
import com.academico.gestion.auditoria.entity.Auditoria;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuditoriaMapper {

    AuditoriaResponse toResponse(Auditoria auditoria);
}
