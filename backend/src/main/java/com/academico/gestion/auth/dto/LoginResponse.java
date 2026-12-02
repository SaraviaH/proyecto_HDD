package com.academico.gestion.auth.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEnMs,
        Long usuarioId,
        String username,
        String nombreCompleto,
        String rol
) {
}
