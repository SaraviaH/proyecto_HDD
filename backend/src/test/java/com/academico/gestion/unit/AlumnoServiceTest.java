package com.academico.gestion.unit;

import com.academico.gestion.alumnos.dto.AlumnoCreateRequest;
import com.academico.gestion.alumnos.dto.AlumnoResponse;
import com.academico.gestion.alumnos.entity.Alumno;
import com.academico.gestion.alumnos.entity.EstadoAlumno;
import com.academico.gestion.alumnos.mapper.AlumnoMapper;
import com.academico.gestion.alumnos.repository.AlumnoRepository;
import com.academico.gestion.alumnos.service.AlumnoService;
import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaService;
import com.academico.gestion.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlumnoServiceTest {

    @Mock
    private AlumnoRepository alumnoRepository;
    @Mock
    private AlumnoMapper alumnoMapper;
    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private AlumnoService alumnoService;

    @Test
    void debeRegistrarAlumnoYAuditar() {
        AlumnoCreateRequest req = new AlumnoCreateRequest(
                "U2026001", "Lucia", "Mendoza", "71234567",
                "lucia@academico.local", "Ingeniería de Sistemas", (short) 5, null
        );
        Alumno guardado = Alumno.builder()
                .id(12L)
                .codigo("U2026001")
                .nombres("Lucia")
                .apellidos("Mendoza")
                .dni("71234567")
                .correo("lucia@academico.local")
                .carrera("Ingeniería de Sistemas")
                .ciclo((short) 5)
                .estado(EstadoAlumno.ACTIVO)
                .build();
        AlumnoResponse dto = new AlumnoResponse(
                12L, "U2026001", "Lucia", "Mendoza", "71234567",
                "lucia@academico.local", "Ingeniería de Sistemas", (short) 5, EstadoAlumno.ACTIVO, null, null
        );

        when(alumnoRepository.existsByCodigoIgnoreCase("U2026001")).thenReturn(false);
        when(alumnoRepository.existsByDni("71234567")).thenReturn(false);
        when(alumnoRepository.existsByCorreoIgnoreCase("lucia@academico.local")).thenReturn(false);
        when(alumnoRepository.save(any(Alumno.class))).thenReturn(guardado);
        when(alumnoMapper.toResponse(guardado)).thenReturn(dto);

        AlumnoResponse res = alumnoService.crear(req);

        assertThat(res.codigo()).isEqualTo("U2026001");
        verify(auditoriaService).registrar(eq(TipoAccion.CREAR), eq("ALUMNOS"), eq(12L), any(String.class));
    }

    @Test
    void debeImpedirEliminarDefinitivamenteAlumnoActivo() {
        Alumno activo = Alumno.builder().id(20L).codigo("U2026002").estado(EstadoAlumno.ACTIVO).build();
        when(alumnoRepository.findById(20L)).thenReturn(Optional.of(activo));

        assertThatThrownBy(() -> alumnoService.eliminar(20L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void debeEliminarDefinitivamenteAlumnoInactivo() {
        Alumno inactivo = Alumno.builder().id(21L).codigo("U2026003").estado(EstadoAlumno.INACTIVO).build();
        when(alumnoRepository.findById(21L)).thenReturn(Optional.of(inactivo));

        alumnoService.eliminar(21L);

        verify(alumnoRepository).delete(inactivo);
        verify(auditoriaService).registrar(eq(TipoAccion.ELIMINAR), eq("ALUMNOS"), eq(21L), any(String.class));
    }
}
