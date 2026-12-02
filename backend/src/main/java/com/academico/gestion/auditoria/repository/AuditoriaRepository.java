package com.academico.gestion.auditoria.repository;

import com.academico.gestion.auditoria.entity.Auditoria;
import com.academico.gestion.auditoria.entity.TipoAccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    Page<Auditoria> findAllByOrderByFechaHoraDesc(Pageable pageable);

    Page<Auditoria> findByModuloIgnoreCaseOrderByFechaHoraDesc(String modulo, Pageable pageable);

    Page<Auditoria> findByAccionOrderByFechaHoraDesc(TipoAccion accion, Pageable pageable);

    List<Auditoria> findTop10ByOrderByFechaHoraDesc();
}
