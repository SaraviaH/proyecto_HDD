package com.academico.gestion.alumnos.repository;

import com.academico.gestion.alumnos.entity.Alumno;
import com.academico.gestion.alumnos.entity.EstadoAlumno;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class AlumnoSpecifications {

    private AlumnoSpecifications() {
    }

    public static Specification<Alumno> conFiltros(String termino, String carrera, EstadoAlumno estado) {
        return (root, query, cb) -> {
            List<Predicate> predicados = new ArrayList<>();

            if (estado != null) {
                predicados.add(cb.equal(root.get("estado"), estado));
            }
            if (carrera != null && !carrera.isBlank()) {
                String patron = "%" + carrera.trim().toLowerCase() + "%";
                predicados.add(cb.like(cb.lower(root.get("carrera")), patron));
            }
            if (termino != null && !termino.isBlank()) {
                String patron = "%" + termino.trim().toLowerCase() + "%";
                predicados.add(cb.or(
                        cb.like(cb.lower(root.get("nombres")), patron),
                        cb.like(cb.lower(root.get("apellidos")), patron),
                        cb.like(cb.lower(root.get("codigo")), patron),
                        cb.like(root.get("dni"), "%" + termino.trim() + "%")
                ));
            }

            return cb.and(predicados.toArray(new Predicate[0]));
        };
    }
}
