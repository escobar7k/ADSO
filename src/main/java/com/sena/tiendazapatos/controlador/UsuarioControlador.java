package com.sena.tiendazapatos.controlador;

import com.sena.tiendazapatos.modelo.Pedido;
import com.sena.tiendazapatos.modelo.Usuario;
import com.sena.tiendazapatos.servicio.PedidoServicio;
import com.sena.tiendazapatos.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador UsuarioControlador
 *
 * Maneja registro, login y gestión de usuarios.
 * Caso de uso: Registrarse (Comprador) / Gestionar usuarios (Admin).
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Controller
public class UsuarioControlador {

    @Autowired
    private UsuarioServicio usuarioServicio;

    // ── Login ──────────────────────────────────────────────────

    /** Muestra el formulario de login. GET /login */
    @GetMapping("/login")
    public String mostrarLogin() {
        return "usuarios/login";
    }

    // ── Registro ───────────────────────────────────────────────

    /** Muestra el formulario de registro. GET /registro */
    @GetMapping("/registro")
    public String mostrarRegistro(Model modelo) {
        modelo.addAttribute("usuario", new Usuario());
        return "usuarios/registro";
    }

    /**
     * Procesa el registro de un nuevo comprador. POST /registro
     * Valida con @Valid y muestra errores si los hay.
     */
    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("usuario") Usuario usuario,
                                    BindingResult errores,
                                    RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "usuarios/registro";
        }
        try {
            usuario.setRol(Usuario.ROL_COMPRADOR);
            usuarioServicio.registrar(usuario);
            flash.addFlashAttribute("exito", "Registro exitoso. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            errores.rejectValue("correo", "error.usuario", e.getMessage());
            return "usuarios/registro";
        }
    }

    // ── Panel Administrador — Gestión de Usuarios ──────────────

    /** Lista todos los usuarios. GET /admin/usuarios */
    @GetMapping("/admin/usuarios")
    public String listarUsuarios(Model modelo) {
        modelo.addAttribute("listaUsuarios", usuarioServicio.listarTodos());
        return "usuarios/gestion";
    }

    /** Muestra formulario para nuevo usuario. GET /admin/usuarios/nuevo */
    @GetMapping("/admin/usuarios/nuevo")
    public String formularioNuevo(Model modelo) {
        modelo.addAttribute("usuario", new Usuario());
        return "usuarios/formulario";
    }

    /** Muestra formulario para editar usuario. GET /admin/usuarios/editar/{id} */
    @GetMapping("/admin/usuarios/editar/{id}")
    public String formularioEditar(@PathVariable Integer id, Model modelo) {
        usuarioServicio.buscarPorId(id)
                .ifPresent(u -> modelo.addAttribute("usuario", u));
        return "usuarios/formulario";
    }

    /** Guarda o actualiza un usuario. POST /admin/usuarios/guardar */
    @PostMapping("/admin/usuarios/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("usuario") Usuario usuario,
                                  BindingResult errores,
                                  RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "usuarios/formulario";
        }
        try {
            if (usuario.getIdUsuario() == null) {
                usuarioServicio.registrar(usuario);
                flash.addFlashAttribute("exito", "Usuario creado correctamente.");
            } else {
                usuarioServicio.actualizar(usuario);
                flash.addFlashAttribute("exito", "Usuario actualizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            errores.rejectValue("correo", "error.usuario", e.getMessage());
            return "usuarios/formulario";
        }
        return "redirect:/admin/usuarios";
    }

    /** Desactiva un usuario. GET /admin/usuarios/desactivar/{id} */
    @GetMapping("/admin/usuarios/desactivar/{id}")
    public String desactivarUsuario(@PathVariable Integer id, RedirectAttributes flash) {
        usuarioServicio.desactivar(id);
        flash.addFlashAttribute("exito", "Usuario desactivado.");
        return "redirect:/admin/usuarios";
    }
}

// ════════════════════════════════════════════════════════════════

/**
 * Controlador PedidoControlador
 *
 * Maneja los pedidos de compra.
 * Caso de uso: Finalizar compra / Ver historial (Comprador).
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Controller
class PedidoControlador {

    @Autowired
    private PedidoServicio pedidoServicio;

    @Autowired
    private UsuarioServicio usuarioServicio;

    /** Historial de pedidos del comprador. GET /pedidos */
    @GetMapping("/pedidos")
    public String historial(Authentication auth, Model modelo) {
        Usuario comprador = usuarioServicio.buscarPorCorreo(auth.getName()).orElseThrow();
        modelo.addAttribute("historial", pedidoServicio.listarPorComprador(comprador));
        return "pedidos/historial";
    }

    /** Formulario de nuevo pedido. GET /pedidos/nuevo */
    @GetMapping("/pedidos/nuevo")
    public String formularioNuevo(Model modelo) {
        modelo.addAttribute("pedido", new Pedido());
        return "pedidos/formulario";
    }

    /** Crea un nuevo pedido. POST /pedidos/guardar */
    @PostMapping("/pedidos/guardar")
    public String guardarPedido(@ModelAttribute Pedido pedido,
                                 Authentication auth,
                                 RedirectAttributes flash) {
        Usuario comprador = usuarioServicio.buscarPorCorreo(auth.getName()).orElseThrow();
        pedido.setComprador(comprador);
        pedidoServicio.crear(pedido);
        flash.addFlashAttribute("exito", "Pedido creado exitosamente.");
        return "redirect:/pedidos";
    }

    /** Cancela un pedido. GET /pedidos/cancelar/{id} */
    @GetMapping("/pedidos/cancelar/{id}")
    public String cancelarPedido(@PathVariable Integer id, RedirectAttributes flash) {
        pedidoServicio.cancelar(id);
        flash.addFlashAttribute("exito", "Pedido cancelado.");
        return "redirect:/pedidos";
    }

    /** Lista todos los pedidos (Admin). GET /admin/pedidos */
    @GetMapping("/admin/pedidos")
    public String listarTodos(Model modelo) {
        modelo.addAttribute("historial", pedidoServicio.listarTodos());
        return "pedidos/historial";
    }
}
