package com.academico.gestion.dashboard.dto;

import com.academico.gestion.auditoria.dto.AuditoriaResponse;

import java.util.List;

public record DashboardResumenResponse(
        long totalUsuariosActivos,
        long totalAlumnosActivos,
        long totalAlumnosInactivos,
        List<AuditoriaResponse> ultimasAcciones
) {
}
