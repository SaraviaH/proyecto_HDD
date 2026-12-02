package com.academico.gestion.alumnos.repository;

import com.academico.gestion.alumnos.entity.Alumno;
import com.academico.gestion.alumnos.entity.EstadoAlumno;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByDni(String dni);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    boolean existsByDniAndIdNot(String dni, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    long countByEstado(EstadoAlumno estado);

    @Query("""
            SELECT a FROM Alumno a
            WHERE (:estado IS NULL OR a.estado = :estado)
              AND (:carrera IS NULL OR LOWER(a.carrera) LIKE LOWER(CONCAT('%', :carrera, '%')))
              AND (:termino IS NULL OR LOWER(a.nombres) LIKE LOWER(CONCAT('%', :termino, '%'))
                   OR LOWER(a.apellidos) LIKE LOWER(CONCAT('%', :termino, '%'))
                   OR LOWER(a.codigo) LIKE LOWER(CONCAT('%', :termino, '%'))
                   OR a.dni LIKE CONCAT('%', :termino, '%'))
            """)
    Page<Alumno> buscarConFiltros(
            @Param("termino") String termino,
            @Param("carrera") String carrera,
            @Param("estado") EstadoAlumno estado,
            Pageable pageable
    );
}
