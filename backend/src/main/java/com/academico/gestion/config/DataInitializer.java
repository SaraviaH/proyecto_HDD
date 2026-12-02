package com.academico.gestion.config;

import com.academico.gestion.usuarios.entity.Rol;
import com.academico.gestion.usuarios.entity.Usuario;
import com.academico.gestion.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.admin-init.username:admin}")
    private String adminUsername;

    @Value("${app.security.admin-init.email:admin@academico.local}")
    private String adminEmail;

    @Value("${app.security.admin-init.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (adminPassword == null || adminPassword.isBlank()) {
            return;
        }
        if (usuarioRepository.existsByUsernameIgnoreCase(adminUsername)) {
            return;
        }
        Usuario admin = Usuario.builder()
                .username(adminUsername)
                .nombreCompleto("Administrador del Sistema")
                .email(adminEmail)
                .passwordHash(passwordEncoder.encode(adminPassword))
                .rol(Rol.ADMIN)
                .activo(true)
                .build();
        usuarioRepository.save(admin);
        log.info("Usuario administrador inicial creado: {}", adminUsername);
    }
}
