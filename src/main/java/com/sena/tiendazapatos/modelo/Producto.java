package com.sena.tiendazapatos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad Producto
 *
 * Representa un zapato publicado en la tienda.
 * Mapeada a la tabla "productos" mediante JPA/Hibernate.
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Entity
@Table(name = "productos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    // ── Estados del producto ───────────────────────────────────
    public static final String ESTADO_BORRADOR      = "BORRADOR";
    public static final String ESTADO_EN_MODERACION = "EN_MODERACION";
    public static final String ESTADO_PUBLICADO     = "PUBLICADO";
    public static final String ESTADO_RECHAZADO     = "RECHAZADO";

    // ── Atributos ──────────────────────────────────────────────

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "marca", length = 100)
    private String marca;

    @NotBlank(message = "La talla es obligatoria")
    @Column(name = "talla", nullable = false, length = 10)
    private String talla;

    @Column(name = "color", length = 50)
    private String color;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio debe ser mayor a 0")
    @Column(name = "precio", nullable = false)
    private Double precio;

    @Min(value = 0, message = "El stock no puede ser negativo")
    @Column(name = "stock", nullable = false)
    private Integer stock = 0;

    @Column(name = "imagen_url", length = 300)
    private String imagenUrl;

    /** Estado de moderación del producto */
    @Column(name = "estado", length = 20)
    private String estado = ESTADO_EN_MODERACION;

    @Column(name = "activo")
    private boolean activo = true;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    // ── Relación Many-to-One con Usuario (Vendedor) ────────────
    /**
     * Relación con el vendedor que publicó el producto.
     * LAZY: no carga el vendedor hasta que se necesite.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_vendedor")
    private Usuario vendedor;

    /**
     * Constructor para publicar nuevo producto.
     *
     * @param nombre      nombre del zapato
     * @param descripcion descripción del zapato
     * @param marca       marca del zapato
     * @param talla       talla del zapato
     * @param color       color del zapato
     * @param precio      precio unitario en COP
     * @param stock       unidades disponibles
     * @param vendedor    usuario vendedor que lo publica
     */
    public Producto(String nombre, String descripcion, String marca,
                    String talla, String color, Double precio,
                    Integer stock, Usuario vendedor) {
        this.nombre      = nombre;
        this.descripcion = descripcion;
        this.marca       = marca;
        this.talla       = talla;
        this.color       = color;
        this.precio      = precio;
        this.stock       = stock;
        this.vendedor    = vendedor;
        this.estado      = ESTADO_EN_MODERACION;
        this.activo      = true;
        this.fechaRegistro = LocalDateTime.now();
    }

    /** Retorna el nombre del vendedor para mostrarlo en las vistas. */
    public String getNombreVendedor() {
        return vendedor != null ? vendedor.getNombreCompleto() : "N/A";
    }
}
