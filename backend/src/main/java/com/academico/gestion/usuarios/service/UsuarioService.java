package com.academico.gestion.usuarios.service;

import com.academico.gestion.auditoria.entity.TipoAccion;
import com.academico.gestion.auditoria.service.AuditoriaService;
import com.academico.gestion.common.dto.PageResponse;
import com.academico.gestion.common.exception.BusinessException;
import com.academico.gestion.common.exception.ResourceNotFoundException;
import com.academico.gestion.config.CacheConfig;
import com.academico.gestion.usuarios.dto.UsuarioCreateRequest;
import com.academico.gestion.usuarios.dto.UsuarioResponse;
import com.academico.gestion.usuarios.dto.UsuarioUpdateRequest;
import com.academico.gestion.usuarios.entity.Usuario;
import com.academico.gestion.usuarios.mapper.UsuarioMapper;
import com.academico.gestion.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final String MODULO = "USUARIOS";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> listar(Boolean activo, Pageable pageable) {
        Page<Usuario> pagina = (activo == null)
                ? usuarioRepository.findAll(pageable)
                : usuarioRepository.findByActivo(activo, pageable);
        return PageResponse.from(pagina.map(usuarioMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Long id) {
        return usuarioMapper.toResponse(buscarEntidad(id));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public UsuarioResponse crear(UsuarioCreateRequest req) {
        String username = req.username().trim();
        String email = req.email().trim().toLowerCase();

        if (usuarioRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessException("Ya existe un usuario con ese nombre de usuario", HttpStatus.CONFLICT);
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("Ya existe un usuario registrado con ese correo", HttpStatus.CONFLICT);
        }

        Usuario nuevo = Usuario.builder()
                .username(username)
                .nombreCompleto(req.nombreCompleto().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(req.password()))
                .rol(req.rol())
                .activo(true)
                .build();

        Usuario guardado = usuarioRepository.save(nuevo);
        auditoriaService.registrar(TipoAccion.CREAR, MODULO, guardado.getId(),
                "Usuario creado: " + guardado.getUsername() + " (" + guardado.getRol() + ")");
        return usuarioMapper.toResponse(guardado);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario entidad = buscarEntidad(id);
        String email = req.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new BusinessException("El correo ya pertenece a otro usuario", HttpStatus.CONFLICT);
        }

        entidad.setNombreCompleto(req.nombreCompleto().trim());
        entidad.setEmail(email);
        entidad.setRol(req.rol());
        if (req.nuevaPassword() != null && !req.nuevaPassword().isBlank()) {
            entidad.setPasswordHash(passwordEncoder.encode(req.nuevaPassword()));
        }

        Usuario actualizado = usuarioRepository.save(entidad);
        auditoriaService.registrar(TipoAccion.EDITAR, MODULO, actualizado.getId(),
                "Usuario actualizado: " + actualizado.getUsername());
        return usuarioMapper.toResponse(actualizado);
    }

    @Transactional
    @CacheEvict(value = CacheConfig.DASHBOARD_RESUMEN_CACHE, allEntries = true)
    public UsuarioResponse cambiarEstado(Long id, boolean activo) {
        Usuario entidad = buscarEntidad(id);
        entidad.setActivo(activo);
        Usuario actualizado = usuarioRepository.save(entidad);

        TipoAccion accion = activo ? TipoAccion.EDITAR : TipoAccion.ELIMINAR;
        String detalle = (activo ? "Usuario reactivado: " : "Usuario desactivado: ") + actualizado.getUsername();
        auditoriaService.registrar(accion, MODULO, actualizado.getId(), detalle);
        return usuarioMapper.toResponse(actualizado);
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }
}
