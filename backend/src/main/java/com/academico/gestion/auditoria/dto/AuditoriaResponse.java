package com.academico.gestion.auditoria.dto;

import com.academico.gestion.auditoria.entity.TipoAccion;

import java.time.OffsetDateTime;

public record AuditoriaResponse(
        Long id,
        Long usuarioId,
        String username,
        TipoAccion accion,
        String modulo,
        Long registroId,
        String detalle,
        OffsetDateTime fechaHora
) {
}
