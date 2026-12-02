package com.academico.gestion.alumnos.dto;

import com.academico.gestion.alumnos.entity.EstadoAlumno;

import java.time.OffsetDateTime;

public record AlumnoResponse(
        Long id,
        String codigo,
        String nombres,
        String apellidos,
        String dni,
        String correo,
        String carrera,
        Short ciclo,
        EstadoAlumno estado,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
}
