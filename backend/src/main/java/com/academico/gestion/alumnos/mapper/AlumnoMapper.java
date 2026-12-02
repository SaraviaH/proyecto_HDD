package com.academico.gestion.alumnos.mapper;

import com.academico.gestion.alumnos.dto.AlumnoResponse;
import com.academico.gestion.alumnos.entity.Alumno;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AlumnoMapper {

    AlumnoResponse toResponse(Alumno alumno);
}
