package com.sena.tiendazapatos.servicio;

import com.sena.tiendazapatos.modelo.Producto;
import com.sena.tiendazapatos.modelo.Usuario;
import com.sena.tiendazapatos.repositorio.ProductoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio ProductoServicio
 *
 * Capa de negocio para la gestión de productos (zapatos).
 * Intermedia entre el controlador y el repositorio JPA.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Service
@Transactional
public class ProductoServicio {

    @Autowired
    private ProductoRepositorio productoRepositorio;

    /**
     * Retorna el catálogo de productos publicados.
     *
     * @return lista de productos con estado PUBLICADO
     */
    public List<Producto> listarPublicados() {
        return productoRepositorio.findByEstadoAndActivoTrue(Producto.ESTADO_PUBLICADO);
    }

    /**
     * Retorna todos los productos (para administrador).
     *
     * @return lista completa de productos
     */
    public List<Producto> listarTodos() {
        return productoRepositorio.findAll();
    }

    /**
     * Busca productos por nombre o marca.
     * Caso de uso: Buscar producto (Comprador).
     *
     * @param termino texto a buscar
     * @return lista de productos que coinciden
     */
    public List<Producto> buscar(String termino) {
        return productoRepositorio.buscarPorNombreOMarca(termino);
    }

    /**
     * Busca un producto por su ID.
     *
     * @param idProducto identificador del producto
     * @return Optional con el producto si existe
     */
    public Optional<Producto> buscarPorId(Integer idProducto) {
        return productoRepositorio.findById(idProducto);
    }

    /**
     * Consulta los productos de un vendedor específico.
     *
     * @param vendedor usuario vendedor
     * @return lista de sus productos
     */
    public List<Producto> listarPorVendedor(Usuario vendedor) {
        return productoRepositorio.findByVendedor(vendedor);
    }

    /**
     * Publica un nuevo producto — lo guarda con estado EN_MODERACION.
     *
     * @param producto datos del producto a publicar
     * @return producto guardado con ID asignado
     */
    public Producto publicar(Producto producto) {
        producto.setEstado(Producto.ESTADO_EN_MODERACION);
        return productoRepositorio.save(producto);
    }

    /**
     * Actualiza los datos de un producto existente.
     *
     * @param producto datos actualizados
     * @return producto actualizado
     */
    public Producto actualizar(Producto producto) {
        return productoRepositorio.save(producto);
    }

    /**
     * Actualiza solo el stock de un producto.
     *
     * @param idProducto identificador del producto
     * @param nuevoStock nuevo valor de stock
     */
    public void actualizarStock(Integer idProducto, Integer nuevoStock) {
        productoRepositorio.findById(idProducto).ifPresent(p -> {
            p.setStock(nuevoStock);
            productoRepositorio.save(p);
        });
    }

    /**
     * Cambia el estado de moderación de un producto.
     *
     * @param idProducto  identificador del producto
     * @param nuevoEstado nuevo estado (PUBLICADO / RECHAZADO)
     */
    public void actualizarEstado(Integer idProducto, String nuevoEstado) {
        productoRepositorio.findById(idProducto).ifPresent(p -> {
            p.setEstado(nuevoEstado);
            productoRepositorio.save(p);
        });
    }

    /**
     * Eliminación lógica de un producto.
     *
     * @param idProducto identificador del producto
     */
    public void eliminar(Integer idProducto) {
        productoRepositorio.findById(idProducto).ifPresent(p -> {
            p.setActivo(false);
            productoRepositorio.save(p);
        });
    }
}
