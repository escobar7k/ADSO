package com.sena.tiendazapatos.servicio;

import com.sena.tiendazapatos.modelo.Usuario;
import com.sena.tiendazapatos.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Servicio UsuarioServicio
 *
 * Capa de servicio para la gestión de usuarios.
 * Implementa UserDetailsService de Spring Security para la autenticación.
 *
 * Anotaciones Spring:
 *   @Service     → indica que es un componente de servicio
 *   @Transactional → gestiona transacciones automáticamente
 *   @Autowired   → inyección de dependencias
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Service
@Transactional
public class UsuarioServicio implements UserDetailsService {

    /** Repositorio inyectado por Spring (Inversión de Control) */
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    /** Encriptador BCrypt para contraseñas */
    @Autowired
    private BCryptPasswordEncoder encriptador;

    // ── Implementación Spring Security ─────────────────────────

    /**
     * Carga el usuario por correo para que Spring Security
     * verifique las credenciales en el login.
     *
     * @param correo correo electrónico del usuario
     * @return UserDetails con credenciales y rol
     * @throws UsernameNotFoundException si el correo no existe
     */
    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepositorio.findByCorreo(correo)
            .orElseThrow(() -> new UsernameNotFoundException(
                "No se encontró usuario con correo: " + correo));

        // Asigna el rol como autoridad de Spring Security (prefijo ROLE_)
        return new User(
            usuario.getCorreo(),
            usuario.getContrasena(),
            Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + usuario.getRol())
            )
        );
    }

    // ── CRUD de usuarios ───────────────────────────────────────

    /**
     * Registra un nuevo usuario cifrando su contraseña con BCrypt.
     *
     * @param usuario datos del nuevo usuario
     * @return usuario guardado con ID asignado
     * @throws IllegalArgumentException si el correo ya está registrado
     */
    public Usuario registrar(Usuario usuario) {
        if (usuarioRepositorio.existsByCorreo(usuario.getCorreo())) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }
        // Cifrar contraseña antes de guardar
        usuario.setContrasena(encriptador.encode(usuario.getContrasena()));
        return usuarioRepositorio.save(usuario);
    }

    /**
     * Retorna todos los usuarios registrados.
     *
     * @return lista de todos los usuarios
     */
    public List<Usuario> listarTodos() {
        return usuarioRepositorio.findAll();
    }

    /**
     * Busca un usuario por su ID.
     *
     * @param idUsuario identificador del usuario
     * @return Optional con el usuario si existe
     */
    public Optional<Usuario> buscarPorId(Integer idUsuario) {
        return usuarioRepositorio.findById(idUsuario);
    }

    /**
     * Busca un usuario por su correo electrónico.
     *
     * @param correo correo del usuario
     * @return Optional con el usuario si existe
     */
    public Optional<Usuario> buscarPorCorreo(String correo) {
        return usuarioRepositorio.findByCorreo(correo);
    }

    /**
     * Actualiza los datos de un usuario existente.
     *
     * @param usuario datos actualizados del usuario
     * @return usuario actualizado
     */
    public Usuario actualizar(Usuario usuario) {
        return usuarioRepositorio.save(usuario);
    }

    /**
     * Desactiva un usuario (eliminación lógica).
     *
     * @param idUsuario identificador del usuario a desactivar
     */
    public void desactivar(Integer idUsuario) {
        usuarioRepositorio.findById(idUsuario).ifPresent(usuario -> {
            usuario.setActivo(false);
            usuarioRepositorio.save(usuario);
        });
    }

    /**
     * Consulta usuarios filtrados por rol.
     *
     * @param rol rol a filtrar
     * @return lista de usuarios con ese rol
     */
    public List<Usuario> listarPorRol(String rol) {
        return usuarioRepositorio.findByRol(rol);
    }
}
