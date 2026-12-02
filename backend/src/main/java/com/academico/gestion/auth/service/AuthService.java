package com.academico.gestion.auth.service;

import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaService;
import com.academico.gestion.auth.dto.LoginRequest;
import com.academico.gestion.auth.dto.LoginResponse;
import com.academico.gestion.security.CustomUserDetails;
import com.academico.gestion.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditoriaService auditoriaService;

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generarToken(userDetails);

        auditoriaService.registrarConActor(
                userDetails.getId(),
                userDetails.getUsername(),
                TipoAccion.LOGIN,
                "AUTENTICACION",
                userDetails.getId(),
                "Inicio de sesión exitoso"
        );

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs(),
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getNombreCompleto(),
                userDetails.getRol().name()
        );
    }
}
