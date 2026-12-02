package com.academico.gestion.unit;

import com.academico.gestion.security.CustomUserDetails;
import com.academico.gestion.security.JwtProperties;
import com.academico.gestion.security.JwtService;
import com.academico.gestion.usuarios.entity.Rol;
import com.academico.gestion.usuarios.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;
    private CustomUserDetails userDetails;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties(
                "ClaveSecretaDePruebaParaJwtTestsMinimo32Caracteres!",
                3600000L
        );
        jwtService = new JwtService(properties);
        Usuario usuario = Usuario.builder()
                .id(1L)
                .username("admin")
                .nombreCompleto("Administrador")
                .email("admin@academico.local")
                .passwordHash("hashed")
                .rol(Rol.ADMIN)
                .activo(true)
                .build();
        userDetails = new CustomUserDetails(usuario);
    }

    @Test
    void debeGenerarYValidarTokenCorrectamente() {
        String token = jwtService.generarToken(userDetails);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extraerUsername(token)).isEqualTo("admin");
        assertThat(jwtService.esTokenValido(token, userDetails)).isTrue();
    }

    @Test
    void debeRechazarSecretCorto() {
        JwtProperties invalidProps = new JwtProperties("corto", 3600000L);
        assertThatThrownBy(() -> new JwtService(invalidProps))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
