package com.academico.gestion.usuarios.controller;

import com.academico.gestion.common.dto.PageResponse;
import com.academico.gestion.usuarios.dto.UsuarioCreateRequest;
import com.academico.gestion.usuarios.dto.UsuarioResponse;
import com.academico.gestion.usuarios.dto.UsuarioUpdateRequest;
import com.academico.gestion.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Administración de cuentas de usuario y roles")
public class UsuarioController {

    private final UsuarioService service;

    @GetMapping
    @Operation(summary = "Listar usuarios paginados")
    public ResponseEntity<PageResponse<UsuarioResponse>> listar(
            @RequestParam(required = false) Boolean activo,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(service.listar(activo, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un usuario por ID")
    public ResponseEntity<UsuarioResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear un nuevo usuario")
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody UsuarioCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos y rol de un usuario")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioUpdateRequest req) {
        return ResponseEntity.ok(service.actualizar(id, req));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar una cuenta de usuario")
    public ResponseEntity<UsuarioResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cambiarEstado(id, false));
    }

    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar una cuenta de usuario")
    public ResponseEntity<UsuarioResponse> activar(@PathVariable Long id) {
        return ResponseEntity.ok(service.cambiarEstado(id, true));
    }
}
