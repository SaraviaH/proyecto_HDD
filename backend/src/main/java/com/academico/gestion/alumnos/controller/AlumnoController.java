package com.academico.gestion.alumnos.controller;

import com.academico.gestion.alumnos.dto.AlumnoCreateRequest;
import com.academico.gestion.alumnos.dto.AlumnoResponse;
import com.academico.gestion.alumnos.dto.AlumnoUpdateRequest;
import com.academico.gestion.alumnos.entity.EstadoAlumno;
import com.academico.gestion.alumnos.service.AlumnoService;
import com.academico.gestion.common.dto.PageResponse;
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
@RequestMapping("/api/alumnos")
@RequiredArgsConstructor
@Tag(name = "Alumnos", description = "Gestión académica de alumnos")
public class AlumnoController {

    private final AlumnoService alumnoService;

    @GetMapping
    @Operation(summary = "Listar alumnos con búsqueda, filtros y paginación")
    public ResponseEntity<PageResponse<AlumnoResponse>> listar(
            @RequestParam(required = false) String termino,
            @RequestParam(required = false) String carrera,
            @RequestParam(required = false) EstadoAlumno estado,
            @PageableDefault(size = 10, sort = "apellidos") Pageable pageable) {
        return ResponseEntity.ok(alumnoService.listar(termino, carrera, estado, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un alumno por ID")
    public ResponseEntity<AlumnoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(alumnoService.obtenerPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar un nuevo alumno")
    public ResponseEntity<AlumnoResponse> crear(@Valid @RequestBody AlumnoCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(alumnoService.crear(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar información de un alumno")
    public ResponseEntity<AlumnoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody AlumnoUpdateRequest request) {
        return ResponseEntity.ok(alumnoService.actualizar(id, request));
    }

    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar un alumno")
    public ResponseEntity<AlumnoResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(alumnoService.desactivar(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar definitivamente un alumno inactivo (solo ADMIN)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        alumnoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
