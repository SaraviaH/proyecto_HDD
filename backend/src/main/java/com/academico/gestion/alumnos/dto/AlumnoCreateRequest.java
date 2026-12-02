package com.academico.gestion.alumnos.dto;

import com.academico.gestion.alumnos.entity.EstadoAlumno;
import jakarta.validation.constraints.*;

public record AlumnoCreateRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20)
        String codigo,

        @NotBlank(message = "Los nombres son obligatorios")
        @Size(max = 100)
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios")
        @Size(max = 100)
        String apellidos,

        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "^[0-9]{8,15}$", message = "El DNI debe contener entre 8 y 15 dígitos")
        String dni,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Formato de correo inválido")
        @Size(max = 120)
        String correo,

        @NotBlank(message = "La carrera es obligatoria")
        @Size(max = 120)
        String carrera,

        @NotNull(message = "El ciclo es obligatorio")
        @Min(value = 1, message = "El ciclo mínimo es 1")
        @Max(value = 12, message = "El ciclo máximo es 12")
        Short ciclo,

        EstadoAlumno estado
) {
}
