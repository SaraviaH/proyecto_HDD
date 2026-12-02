package com.academico.gestion.unit;

import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaService;
import com.academico.gestion.auth.dto.LoginRequest;
import com.academico.gestion.auth.dto.LoginResponse;
import com.academico.gestion.auth.service.AuthService;
import com.academico.gestion.security.CustomUserDetails;
import com.academico.gestion.security.JwtService;
import com.academico.gestion.usuarios.entity.Rol;
import com.academico.gestion.usuarios.entity.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuditoriaService auditoriaService;

    @InjectMocks
    private AuthService authService;

    @Test
    void debeAutenticarYRegistrarLoginEnAuditoria() {
        Usuario usuario = Usuario.builder()
                .id(10L)
                .username("operador1")
                .nombreCompleto("Operador Uno")
                .email("op1@academico.local")
                .passwordHash("bcrypt-hash")
                .rol(Rol.OPERADOR)
                .activo(true)
                .build();
        CustomUserDetails details = new CustomUserDetails(usuario);
        Authentication auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(jwtService.generarToken(details)).thenReturn("jwt-token-valido");
        when(jwtService.getExpirationMs()).thenReturn(86400000L);

        LoginResponse response = authService.login(new LoginRequest("operador1", "Secreto123!"));

        assertThat(response.token()).isEqualTo("jwt-token-valido");
        assertThat(response.rol()).isEqualTo("OPERADOR");
        verify(auditoriaService).registrarConActor(
                eq(10L),
                eq("operador1"),
                eq(TipoAccion.LOGIN),
                eq("AUTENTICACION"),
                eq(10L),
                any(String.class)
        );
    }
}
