package com.sena.tiendazapatos.modelo;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entidad Usuario
 *
 * Representa los actores del sistema: COMPRADOR, VENDEDOR y ADMINISTRADOR.
 * Mapeada a la tabla "usuarios" mediante JPA/Hibernate.
 * Usada por Spring Security para autenticación.
 *
 * Anotaciones JPA:
 *   @Entity    → indica que es una entidad de base de datos
 *   @Table     → especifica el nombre de la tabla
 *   @Id        → clave primaria
 *   @Column    → columna de la tabla
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    // ── Constantes de roles ────────────────────────────────────
    public static final String ROL_COMPRADOR     = "COMPRADOR";
    public static final String ROL_VENDEDOR      = "VENDEDOR";
    public static final String ROL_ADMINISTRADOR = "ADMINISTRADOR";

    // ── Atributos mapeados a columnas ──────────────────────────

    /** Identificador único autoincremental */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    /** Nombre del usuario — requerido */
    @NotBlank(message = "El nombre es obligatorio")
    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    /** Apellido del usuario — requerido */
    @NotBlank(message = "El apellido es obligatorio")
    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    /** Correo electrónico único — usado para iniciar sesión */
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    @Column(name = "correo", nullable = false, unique = true, length = 150)
    private String correo;

    /** Contraseña cifrada con BCrypt por Spring Security */
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, message = "La contraseña debe tener mínimo 4 caracteres")
    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasena;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "direccion", length = 255)
    private String direccion;

    /** Rol del usuario: COMPRADOR, VENDEDOR o ADMINISTRADOR */
    @Column(name = "rol", nullable = false, length = 20)
    private String rol = ROL_COMPRADOR;

    @Column(name = "activo")
    private boolean activo = true;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    // ── Relación con productos publicados (si es Vendedor) ─────
    @OneToMany(mappedBy = "vendedor", fetch = FetchType.LAZY)
    private List<Producto> productosPublicados;

    // ── Relación con pedidos realizados (si es Comprador) ──────
    @OneToMany(mappedBy = "comprador", fetch = FetchType.LAZY)
    private List<Pedido> pedidosRealizados;

    /**
     * Constructor de registro (sin ID, sin fecha).
     *
     * @param nombre      nombre del usuario
     * @param apellido    apellido del usuario
     * @param correo      correo electrónico
     * @param contrasena  contraseña (se cifrará con BCrypt)
     * @param telefono    número de teléfono
     * @param direccion   dirección de envío
     * @param rol         rol asignado
     */
    public Usuario(String nombre, String apellido, String correo,
                   String contrasena, String telefono, String direccion, String rol) {
        this.nombre      = nombre;
        this.apellido    = apellido;
        this.correo      = correo;
        this.contrasena  = contrasena;
        this.telefono    = telefono;
        this.direccion   = direccion;
        this.rol         = rol;
        this.activo      = true;
        this.fechaRegistro = LocalDateTime.now();
    }

    /** Retorna el nombre completo del usuario. */
    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
