package com.sena.tiendazapatos.repositorio;

import com.sena.tiendazapatos.modelo.Pedido;
import com.sena.tiendazapatos.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositorio PedidoRepositorio
 *
 * Operaciones CRUD para la entidad Pedido.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Repository
public interface PedidoRepositorio extends JpaRepository<Pedido, Integer> {

    /**
     * Consulta el historial de pedidos de un comprador.
     * Ordena del más reciente al más antiguo.
     *
     * @param comprador usuario comprador
     * @return lista de pedidos del comprador
     */
    List<Pedido> findByCompradorOrderByFechaPedidoDesc(Usuario comprador);

    /**
     * Consulta pedidos por estado.
     *
     * @param estado estado a filtrar
     * @return lista de pedidos con ese estado
     */
    List<Pedido> findByEstado(String estado);
}
