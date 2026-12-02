package com.academico.gestion.unit;

import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaService;
import com.academico.gestion.common.exception.BusinessException;
import com.academico.gestion.usuarios.dto.UsuarioCreateRequest;
import com.academico.gestion.usuarios.dto.UsuarioResponse;
import com.academico.gestion.usuarios.entity.Rol;
import com.academico.gestion.usuarios.entity.Usuario;
import com.academico.gestion.usuarios.mapper.UsuarioMapper;
import com.academico.gestion.usuarios.repository.UsuarioRepository;
import com.academico.gestion.usuarios.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioMapper usuarioMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void debeCrearUsuarioConHashYRegistrarAuditoria() {
        UsuarioCreateRequest req = new UsuarioCreateRequest(
                "nuevo_op", "Nuevo Operador", "op@academico.local", "ClaveSegura99", Rol.OPERADOR
        );
        Usuario saved = Usuario.builder()
                .id(5L)
                .username("nuevo_op")
                .nombreCompleto("Nuevo Operador")
                .email("op@academico.local")
                .passwordHash("hashed")
                .rol(Rol.OPERADOR)
                .activo(true)
                .build();
        UsuarioResponse dto = new UsuarioResponse(5L, "nuevo_op", "Nuevo Operador", "op@academico.local", Rol.OPERADOR, true, null, null);

        when(usuarioRepository.existsByUsernameIgnoreCase("nuevo_op")).thenReturn(false);
        when(usuarioRepository.existsByEmailIgnoreCase("op@academico.local")).thenReturn(false);
        when(passwordEncoder.encode("ClaveSegura99")).thenReturn("hashed");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(saved);
        when(usuarioMapper.toResponse(saved)).thenReturn(dto);

        UsuarioResponse res = usuarioService.crear(req);

        assertThat(res.id()).isEqualTo(5L);
        assertThat(res.rol()).isEqualTo(Rol.OPERADOR);
        verify(auditoriaService).registrar(eq(TipoAccion.CREAR), eq("USUARIOS"), eq(5L), any(String.class));
    }

    @Test
    void debeRechazarUsuarioDuplicado() {
        UsuarioCreateRequest req = new UsuarioCreateRequest(
                "admin", "Admin", "admin@academico.local", "ClaveSegura99", Rol.ADMIN
        );
        when(usuarioRepository.existsByUsernameIgnoreCase("admin")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.crear(req))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void debeDesactivarUsuarioYRegistrarAuditoria() {
        Usuario u = Usuario.builder().id(8L).username("op2").activo(true).rol(Rol.OPERADOR).build();
        UsuarioResponse dto = new UsuarioResponse(8L, "op2", "Op 2", "op2@academico.local", Rol.OPERADOR, false, null, null);

        when(usuarioRepository.findById(8L)).thenReturn(Optional.of(u));
        when(usuarioRepository.save(u)).thenReturn(u);
        when(usuarioMapper.toResponse(u)).thenReturn(dto);

        UsuarioResponse res = usuarioService.cambiarEstado(8L, false);

        assertThat(res.activo()).isFalse();
        verify(auditoriaService).registrar(eq(TipoAccion.ELIMINAR), eq("USUARIOS"), eq(8L), any(String.class));
    }
}
