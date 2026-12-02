package com.academico.gestion.alumnos.service;

import com.academico.gestion.alumnos.dto.AlumnoCreateRequest;
import com.academico.gestion.alumnos.dto.AlumnoResponse;
import com.academico.gestion.alumnos.dto.AlumnoUpdateRequest;
import com.academico.gestion.alumnos.entity.Alumno;
import com.academico.gestion.alumnos.entity.EstadoAlumno;
import com.academico.gestion.alumnos.mapper.AlumnoMapper;
import com.academico.gestion.alumnos.repository.AlumnoRepository;
import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaService;
import com.academico.gestion.common.dto.PageResponse;
import com.academico.gestion.common.exception.BusinessException;
import com.academico.gestion.common.exception.ResourceNotFoundException;
import com.academico.gestion.config.CacheConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlumnoService {

    private static final String MODULO = "ALUMNOS";

    private final AlumnoRepository alumnoRepository;
    private final AlumnoMapper alumnoMapper;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public PageResponse<AlumnoResponse> listar(String termino, String carrera, EstadoAlumno estado, Pageable pageable) {
        String filtroTermino = normalizarFiltro(termino);
        String filtroCarrera = normalizarFiltro(carrera);
        Page<Alumno> pagina = alumnoRepository.buscarConFiltros(filtroTermino, filtroCarrera, estado, pageable);
        return PageResponse.from(pagina.map(alumnoMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public AlumnoResponse obtenerPorId(Long id) {
        return alumnoMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public AlumnoResponse crear(AlumnoCreateRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        String dni = req.dni().trim();
        String correo = req.correo().trim().toLowerCase();

        validarUnicidadCreacion(codigo, dni, correo);

        Alumno nuevo = Alumno.builder()
                .codigo(codigo)
                .nombres(req.nombres().trim())
                .apellidos(req.apellidos().trim())
                .dni(dni)
                .correo(correo)
                .carrera(req.carrera().trim())
                .ciclo(req.ciclo())
                .estado(req.estado() != null ? req.estado() : EstadoAlumno.ACTIVO)
                .build();

        Alumno guardado = alumnoRepository.save(nuevo);
        auditoriaService.registrar(TipoAccion.CREAR, MODULO, guardado.getId(),
                "Alumno registrado: " + guardado.getCodigo() + " - " + guardado.getApellidos());
        return alumnoMapper.toResponse(guardado);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public AlumnoResponse actualizar(Long id, AlumnoUpdateRequest req) {
        Alumno entidad = buscarEntidad(id);
        String codigo = req.codigo().trim().toUpperCase();
        String dni = req.dni().trim();
        String correo = req.correo().trim().toLowerCase();

        validarUnicidadActualizacion(codigo, dni, correo, id);

        entidad.setCodigo(codigo);
        entidad.setNombres(req.nombres().trim());
        entidad.setApellidos(req.apellidos().trim());
        entidad.setDni(dni);
        entidad.setCorreo(correo);
        entidad.setCarrera(req.carrera().trim());
        entidad.setCiclo(req.ciclo());
        entidad.setEstado(req.estado());

        Alumno actualizado = alumnoRepository.save(entidad);
        auditoriaService.registrar(TipoAccion.EDITAR, MODULO, actualizado.getId(),
                "Alumno actualizado: " + actualizado.getCodigo());
        return alumnoMapper.toResponse(actualizado);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public AlumnoResponse desactivar(Long id) {
        Alumno entidad = buscarEntidad(id);
        entidad.setEstado(EstadoAlumno.INACTIVO);
        Alumno actualizado = alumnoRepository.save(entidad);
        auditoriaService.registrar(TipoAccion.ELIMINAR, MODULO, actualizado.getId(),
                "Alumno desactivado: " + actualizado.getCodigo());
        return alumnoMapper.toResponse(actualizado);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public void eliminar(Long id) {
        Alumno entidad = buscarEntidad(id);
        if (entidad.getEstado() == EstadoAlumno.ACTIVO) {
            throw new BusinessException("Solo se pueden eliminar definitivamente alumnos en estado INACTIVO");
        }
        alumnoRepository.delete(entidad);
        auditoriaService.registrar(TipoAccion.ELIMINAR, MODULO, id,
                "Alumno eliminado definitivamente: " + entidad.getCodigo());
    }

    private void validarUnicidadCreacion(String codigo, String dni, String correo) {
        if (alumnoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessException("Ya existe un alumno con el código indicado", HttpStatus.CONFLICT);
        }
        if (alumnoRepository.existsByDni(dni)) {
            throw new BusinessException("Ya existe un alumno con el DNI indicado", HttpStatus.CONFLICT);
        }
        if (alumnoRepository.existsByCorreoIgnoreCase(correo)) {
            throw new BusinessException("Ya existe un alumno con el correo indicado", HttpStatus.CONFLICT);
        }
    }

    private void validarUnicidadActualizacion(String codigo, String dni, String correo, Long id) {
        if (alumnoRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, id)) {
            throw new BusinessException("El código ya pertenece a otro alumno", HttpStatus.CONFLICT);
        }
        if (alumnoRepository.existsByDniAndIdNot(dni, id)) {
            throw new BusinessException("El DNI ya pertenece a otro alumno", HttpStatus.CONFLICT);
        }
        if (alumnoRepository.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new BusinessException("El correo ya pertenece a otro alumno", HttpStatus.CONFLICT);
        }
    }

    private Alumno buscarEntidad(Long id) {
        return alumnoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alumno no encontrado con id: " + id));
    }

    private String normalizarFiltro(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}
