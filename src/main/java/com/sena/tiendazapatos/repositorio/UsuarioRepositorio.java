package com.sena.tiendazapatos.repositorio;

import com.sena.tiendazapatos.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio UsuarioRepositorio
 *
 * Extiende JpaRepository para operaciones CRUD automáticas
 * sobre la entidad Usuario sin escribir SQL manual.
 * Spring Data JPA genera la implementación en tiempo de ejecución.
 *
 * Métodos heredados de JpaRepository:
 *   save(), findById(), findAll(), deleteById(), count(), etc.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Repository
public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    /**
     * Busca un usuario por su correo electrónico.
     * Usado por Spring Security para autenticación.
     *
     * @param correo correo del usuario
     * @return Optional con el usuario si existe
     */
    Optional<Usuario> findByCorreo(String correo);

    /**
     * Verifica si existe un usuario con ese correo.
     * Usado para evitar registros duplicados.
     *
     * @param correo correo a verificar
     * @return true si el correo ya está registrado
     */
    boolean existsByCorreo(String correo);

    /**
     * Busca todos los usuarios con un rol específico.
     *
     * @param rol rol a filtrar (COMPRADOR, VENDEDOR, ADMINISTRADOR)
     * @return lista de usuarios con ese rol
     */
    List<Usuario> findByRol(String rol);

    /**
     * Busca usuarios activos con un rol específico.
     *
     * @param rol    rol a filtrar
     * @param activo true para activos, false para inactivos
     * @return lista de usuarios activos con ese rol
     */
    List<Usuario> findByRolAndActivo(String rol, boolean activo);
}
