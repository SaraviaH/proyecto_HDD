package com.academico.gestion.auditoria.service;

import com.academico.gestion.auditoria.entity.Auditoria;
import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.repository.AuditoriaRepository;
import com.academico.gestion.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

    @Transactional
    public void registrar(TipoAccion accion, String modulo, Long registroId, String detalle) {
        Long usuarioId = null;
        String username = "sistema";

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails userDetails) {
            usuarioId = userDetails.getId();
            username = userDetails.getUsername();
        } else if (auth != null && auth.getName() != null) {
            username = auth.getName();
        }

        registrarConActor(usuarioId, username, accion, modulo, registroId, detalle);
    }

    @Transactional
    public void registrarConActor(Long usuarioId, String username, TipoAccion accion,
                                  String modulo, Long registroId, String detalle) {
        Auditoria registro = Auditoria.builder()
                .usuarioId(usuarioId)
                .username(username)
                .accion(accion)
                .modulo(modulo)
                .registroId(registroId)
                .detalle(detalle)
                .build();
        auditoriaRepository.save(registro);
    }
}
