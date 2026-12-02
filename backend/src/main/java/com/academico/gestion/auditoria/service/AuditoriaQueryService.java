package com.academico.gestion.auditoria.service;

import com.academico.gestion.auditoria.dto.AuditoriaResponse;
import com.academico.gestion.auditoria.entity.Auditoria;
import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.mapper.AuditoriaMapper;
import com.academico.gestion.auditoria.repository.AuditoriaRepository;
import com.academico.gestion.common.dto.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaQueryService {

    private final AuditoriaRepository auditoriaRepository;
    private final AuditoriaMapper auditoriaMapper;

    @Transactional(readOnly = true)
    public PageResponse<AuditoriaResponse> listar(String modulo, TipoAccion accion, Pageable pageable) {
        Page<Auditoria> pagina;
        if (modulo != null && !modulo.isBlank()) {
            pagina = auditoriaRepository.findByModuloIgnoreCaseOrderByFechaHoraDesc(modulo.trim(), pageable);
        } else if (accion != null) {
            pagina = auditoriaRepository.findByAccionOrderByFechaHoraDesc(accion, pageable);
        } else {
            pagina = auditoriaRepository.findAllByOrderByFechaHoraDesc(pageable);
        }
        return PageResponse.from(pagina.map(auditoriaMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> obtenerUltimasAcciones() {
        return auditoriaRepository.findTop10ByOrderByFechaHoraDesc()
                .stream()
                .map(auditoriaMapper::toResponse)
                .toList();
    }
}
