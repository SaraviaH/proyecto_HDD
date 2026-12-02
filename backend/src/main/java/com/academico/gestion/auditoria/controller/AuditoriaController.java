package com.academico.gestion.auditoria.controller;

import com.academico.gestion.auditoria.dto.AuditoriaResponse;
import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaQueryService;
import com.academico.gestion.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
@Tag(name = "Auditoría", description = "Consulta cronológica de operaciones del sistema")
public class AuditoriaController {

    private final AuditoriaQueryService auditoriaQueryService;

    @GetMapping
    @Operation(summary = "Consultar historial de auditoría paginado")
    public ResponseEntity<PageResponse<AuditoriaResponse>> listar(
            @RequestParam(required = false) String modulo,
            @RequestParam(required = false) TipoAccion accion,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(auditoriaQueryService.listar(modulo, accion, pageable));
    }
}
