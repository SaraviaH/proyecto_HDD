package com.academico.gestion.dashboard.service;

import com.academico.gestion.alumnos.entity.EstadoAlumno;
import com.academico.gestion.alumnos.repository.AlumnoRepository;
import com.academico.gestion.auditoria.dto.AuditoriaResponse;
import com.academico.gestion.auditoria.service.AuditoriaQueryService;
import com.academico.gestion.config.CacheConfig;
import com.academico.gestion.dashboard.dto.DashboardResumenResponse;
import com.academico.gestion.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UsuarioRepository usuarioRepository;
    private final AlumnoRepository alumnoRepository;
    private final AuditoriaQueryService auditoriaQueryService;

    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, key = "'resumen'")
    public DashboardResumenResponse obtenerResumen() {
        long usuariosActivos = usuarioRepository.countByActivoTrue();
        long alumnosActivos = alumnoRepository.countByEstado(EstadoAlumno.ACTIVO);
        long alumnosInactivos = alumnoRepository.countByEstado(EstadoAlumno.INACTIVO);
        List<AuditoriaResponse> ultimas = auditoriaQueryService.obtenerUltimasAcciones();

        return new DashboardResumenResponse(
                usuariosActivos,
                alumnosActivos,
                alumnosInactivos,
                ultimas
        );
    }
}
