package com.academico.gestion.usuarios.mapper;

import com.academico.gestion.usuarios.dto.UsuarioResponse;
import com.academico.gestion.usuarios.entity.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    UsuarioResponse toResponse(Usuario usuario);
}
