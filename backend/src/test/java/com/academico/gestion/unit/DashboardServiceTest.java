package com.academico.gestion.unit;

import com.academico.gestion.alumnos.entity.EstadoAlumno;
import com.academico.gestion.alumnos.repository.AlumnoRepository;
import com.academico.gestion.auditoria.dto.AuditoriaResponse;
import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaQueryService;
import com.academico.gestion.dashboard.dto.DashboardResumenResponse;
import com.academico.gestion.dashboard.service.DashboardService;
import com.academico.gestion.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private AlumnoRepository alumnoRepository;
    @Mock
    private AuditoriaQueryService auditoriaQueryService;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void debeRetornarResumenConTotalesYUltimasAcciones() {
        when(usuarioRepository.countByActivoTrue()).thenReturn(4L);
        when(alumnoRepository.countByEstado(EstadoAlumno.ACTIVO)).thenReturn(25L);
        when(alumnoRepository.countByEstado(EstadoAlumno.INACTIVO)).thenReturn(3L);
        when(auditoriaQueryService.obtenerUltimasAcciones()).thenReturn(List.of(
                new AuditoriaResponse(1L, 1L, "admin", TipoAccion.LOGIN, "AUTENTICACION", 1L, "Login", OffsetDateTime.now())
        ));

        DashboardResumenResponse res = dashboardService.obtenerResumen();

        assertThat(res.totalUsuariosActivos()).isEqualTo(4L);
        assertThat(res.totalAlumnosActivos()).isEqualTo(25L);
        assertThat(res.totalAlumnosInactivos()).isEqualTo(3L);
        assertThat(res.ultimasAcciones()).hasSize(1);
    }
}
