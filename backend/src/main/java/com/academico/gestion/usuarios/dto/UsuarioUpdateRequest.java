package com.academico.gestion.usuarios.dto;

import com.academico.gestion.usuarios.entity.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioUpdateRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120)
        String nombreCompleto,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "Formato de correo inválido")
        @Size(max = 120)
        String email,

        @NotNull(message = "El rol es obligatorio")
        Rol rol,

        @Size(min = 8, max = 100, message = "La nueva contraseña debe tener al menos 8 caracteres")
        String nuevaPassword
) {
}
