package com.academico.gestion.usuarios.dto;

import com.academico.gestion.usuarios.entity.Rol;

import java.time.OffsetDateTime;

public record UsuarioResponse(
        Long id,
        String username,
        String nombreCompleto,
        String email,
        Rol rol,
        boolean activo,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn
) {
}
