package com.sena.tiendazapatos.repositorio;

import com.sena.tiendazapatos.modelo.Producto;
import com.sena.tiendazapatos.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio ProductoRepositorio
 *
 * Operaciones CRUD y consultas personalizadas para Producto.
 * Spring Data JPA genera las implementaciones automáticamente.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Repository
public interface ProductoRepositorio extends JpaRepository<Producto, Integer> {

    /**
     * Consulta los productos con estado PUBLICADO para el catálogo.
     *
     * @return lista de productos publicados y activos
     */
    List<Producto> findByEstadoAndActivoTrue(String estado);

    /**
     * Busca productos publicados por nombre o marca (búsqueda parcial).
     * Usa JPQL con LIKE para coincidencia parcial sin distinción de mayúsculas.
     *
     * @param termino texto a buscar
     * @return lista de productos que coinciden
     */
    @Query("SELECT p FROM Producto p WHERE p.activo = true AND p.estado = 'PUBLICADO' " +
           "AND (LOWER(p.nombre) LIKE LOWER(CONCAT('%', :termino, '%')) " +
           "OR LOWER(p.marca) LIKE LOWER(CONCAT('%', :termino, '%')))")
    List<Producto> buscarPorNombreOMarca(@Param("termino") String termino);

    /**
     * Consulta los productos de un vendedor específico.
     *
     * @param vendedor usuario vendedor
     * @return lista de productos del vendedor
     */
    List<Producto> findByVendedor(Usuario vendedor);

    /**
     * Consulta productos por estado (para moderación).
     *
     * @param estado estado a filtrar
     * @return lista de productos con ese estado
     */
    List<Producto> findByEstado(String estado);
}
