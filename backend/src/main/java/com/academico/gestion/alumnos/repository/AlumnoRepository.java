package com.academico.gestion.alumnos.repository;

import com.academico.gestion.alumnos.entity.Alumno;
import com.academico.gestion.alumnos.entity.EstadoAlumno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AlumnoRepository extends JpaRepository<Alumno, Long>, JpaSpecificationExecutor<Alumno> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByDni(String dni);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    boolean existsByDniAndIdNot(String dni, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    long countByEstado(EstadoAlumno estado);
}
