package com.proyecto.apidatos.servicios;

import com.proyecto.apidatos.dtos.UsuarioDTO;
import com.proyecto.apidatos.entidades.RolEntidad;
import com.proyecto.apidatos.entidades.UsuarioEntidad;
import com.proyecto.apidatos.mapeadores.UsuarioMapeador;
import com.proyecto.apidatos.repositorios.RolRepositorio;
import com.proyecto.apidatos.repositorios.UsuarioRepositorio;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio para la API de datos.
 *
 * Notas de compatibilidad con el código existente:
 * - UsuarioMapeador ofrece métodos estáticos: entidadADto(...) y
 * dtoAEntidad(dto, rol).
 * - UsuarioRepositorio devuelve UsuarioEntidad con findByEmail(...) (no
 * Optional).
 *
 * Cambios realizados aquí respecto al original:
 * - Si el DTO de creación/actualización trae una contraseña en texto plano, se
 * la hashea antes de guardar.
 * - Si el DTO no trae contraseña al crear, se aplica la contraseña inicial
 * "tsk006" (como antes).
 */
@Service
public class UsuarioServicioDatos {

    private final UsuarioRepositorio usuarioRepositorio;
    private final RolRepositorio rolRepositorio;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioServicioDatos(UsuarioRepositorio usuarioRepositorio, RolRepositorio rolRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.rolRepositorio = rolRepositorio;
    }

    public List<UsuarioDTO> listarTodos() {
        return usuarioRepositorio.findAll()
                .stream()
                .map(UsuarioMapeador::entidadADto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UsuarioDTO buscarPorEmail(String email) {
        UsuarioEntidad e = usuarioRepositorio.findByEmail(email);
        return UsuarioMapeador.entidadADto(e);
    }

    @Transactional
    public UsuarioDTO crearUsuario(UsuarioDTO dto) {
        // Si el cliente envía una contraseña, la respetamos (pero la hasheamos si está
        // en texto plano).
        // Si no viene contraseña, mantenemos comportamiento original: asignar "tsk006".
        String passwordInicial = "tsk006";

        RolEntidad rol = null;
        if (dto.getRolId() != null) {
            Integer rid = dto.getRolId();
            rol = rolRepositorio.findById(rid).orElse(null);
        }

        UsuarioEntidad entidad = UsuarioMapeador.dtoAEntidad(dto, rol);

        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            entidad.setPassword(passwordEncoder.encode(passwordInicial));
        } else {
            String posible = dto.getPassword();
            if (isBcryptHash(posible)) {
                entidad.setPassword(posible);
            } else {
                entidad.setPassword(passwordEncoder.encode(posible));
            }
        }

        entidad.setFechaCreacion(LocalDateTime.now());
        if (entidad.getActivo() == null)
            entidad.setActivo(Boolean.TRUE);

        UsuarioEntidad guardada = usuarioRepositorio.save(entidad);
        return UsuarioMapeador.entidadADto(guardada);
    }

    @Transactional
    public UsuarioDTO actualizarUsuarioPorEmail(String email, UsuarioDTO dto) {
        UsuarioEntidad existente = usuarioRepositorio.findByEmail(email);
        if (existente == null)
            return null;

        if (dto.getNombre() != null)
            existente.setNombre(dto.getNombre());
        if (dto.getEmail() != null)
            existente.setEmail(dto.getEmail());
        if (dto.getActivo() != null)
            existente.setActivo(dto.getActivo());

        if (dto.getPassword() != null) {
            String posible = dto.getPassword();
            if (isBcryptHash(posible)) {
                existente.setPassword(posible);
            } else {
                existente.setPassword(passwordEncoder.encode(posible));
            }
        }

        if (dto.getRolId() != null) {
            Integer rid = dto.getRolId();
            RolEntidad rol = rolRepositorio.findById(rid).orElse(null);
            existente.setRol(rol);
        }

        if (dto.getTokenSecret() != null) {
            existente.setTokenSecret(dto.getTokenSecret());
        }
        if (dto.getCodigoRecuperacion() != null) {
            existente.setCodigoRecuperacion(dto.getCodigoRecuperacion());
        }
        if (dto.getFechaExpiracionCodigo() != null) {
            existente.setFechaExpiracionCodigo(dto.getFechaExpiracionCodigo());
        }

        UsuarioEntidad actualizado = usuarioRepositorio.save(existente);
        return UsuarioMapeador.entidadADto(actualizado);
    }

    @Transactional
    public void eliminarPorEmail(String email) {
        usuarioRepositorio.deleteByEmail(email);
    }

    private boolean isBcryptHash(String s) {
        if (s == null)
            return false;
        return (s.startsWith("$2a$") || s.startsWith("$2b$") || s.startsWith("$2y$")) && s.length() >= 50;
    }
}
