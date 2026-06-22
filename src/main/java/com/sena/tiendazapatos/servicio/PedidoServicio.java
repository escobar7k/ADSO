package com.sena.tiendazapatos.servicio;

import com.sena.tiendazapatos.modelo.Pedido;
import com.sena.tiendazapatos.modelo.Usuario;
import com.sena.tiendazapatos.repositorio.PedidoRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Servicio PedidoServicio
 *
 * Capa de negocio para la gestión de pedidos.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Service
@Transactional
public class PedidoServicio {

    @Autowired
    private PedidoRepositorio pedidoRepositorio;

    /** Crea un nuevo pedido. */
    public Pedido crear(Pedido pedido) {
        return pedidoRepositorio.save(pedido);
    }

    /** Lista todos los pedidos (Administrador). */
    public List<Pedido> listarTodos() {
        return pedidoRepositorio.findAll();
    }

    /** Lista el historial de pedidos de un comprador. */
    public List<Pedido> listarPorComprador(Usuario comprador) {
        return pedidoRepositorio.findByCompradorOrderByFechaPedidoDesc(comprador);
    }

    /** Busca un pedido por ID. */
    public Optional<Pedido> buscarPorId(Integer idPedido) {
        return pedidoRepositorio.findById(idPedido);
    }

    /** Cancela un pedido (elimina lógicamente). */
    public void cancelar(Integer idPedido) {
        pedidoRepositorio.findById(idPedido).ifPresent(p -> {
            p.setEstado(Pedido.ESTADO_CANCELADO);
            pedidoRepositorio.save(p);
        });
    }
}
