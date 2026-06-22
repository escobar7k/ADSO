package com.sena.tiendazapatos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad Pedido
 *
 * Representa una orden de compra realizada por un comprador.
 * Mapeada a la tabla "pedidos" mediante JPA/Hibernate.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
public class Pedido {

    // ── Estados del pedido ─────────────────────────────────────
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_PAGADO    = "PAGADO";
    public static final String ESTADO_ENVIADO   = "ENVIADO";
    public static final String ESTADO_ENTREGADO = "ENTREGADO";
    public static final String ESTADO_CANCELADO = "CANCELADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    /** Comprador que realizó el pedido — relación Many-to-One */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_comprador", nullable = false)
    private Usuario comprador;

    @Column(name = "total", nullable = false)
    private Double total;

    @Column(name = "estado", length = 15)
    private String estado = ESTADO_PENDIENTE;

    @NotBlank(message = "La dirección de envío es obligatoria")
    @Column(name = "direccion_envio", length = 255)
    private String direccionEnvio;

    @Column(name = "fecha_pedido", updatable = false)
    private LocalDateTime fechaPedido = LocalDateTime.now();

    /**
     * Constructor para crear nuevo pedido.
     *
     * @param comprador     usuario comprador
     * @param total         total del pedido en COP
     * @param direccionEnvio dirección de entrega
     */
    public Pedido(Usuario comprador, Double total, String direccionEnvio) {
        this.comprador     = comprador;
        this.total         = total;
        this.direccionEnvio = direccionEnvio;
        this.estado        = ESTADO_PENDIENTE;
        this.fechaPedido   = LocalDateTime.now();
    }

    /** Retorna el nombre del comprador para las vistas. */
    public String getNombreComprador() {
        return comprador != null ? comprador.getNombreCompleto() : "N/A";
    }
}
