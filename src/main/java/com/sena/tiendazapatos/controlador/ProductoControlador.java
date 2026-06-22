package com.sena.tiendazapatos.controlador;

import com.sena.tiendazapatos.modelo.Producto;
import com.sena.tiendazapatos.modelo.Usuario;
import com.sena.tiendazapatos.servicio.ProductoServicio;
import com.sena.tiendazapatos.servicio.UsuarioServicio;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

/**
 * Controlador ProductoControlador
 *
 * Maneja las peticiones HTTP relacionadas con productos (zapatos).
 * Usa Spring MVC con anotaciones @Controller, @GetMapping y @PostMapping.
 *
 * Casos de uso cubiertos:
 *   - Buscar producto (Comprador)        → GET /catalogo/buscar
 *   - Ver ficha producto (Comprador)     → GET /catalogo/ficha/{id}
 *   - Publicar producto (Vendedor)       → POST /vendedor/productos/guardar
 *   - Actualizar inventario (Vendedor)   → POST /vendedor/productos/stock
 *   - Moderar productos (Admin)          → POST /admin/productos/estado
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Controller
public class ProductoControlador {

    @Autowired
    private ProductoServicio productoServicio;

    @Autowired
    private UsuarioServicio usuarioServicio;

    // ── Catálogo público ───────────────────────────────────────

    /** Página de inicio — redirige al catálogo */
    @GetMapping("/")
    public String inicio() {
        return "redirect:/catalogo";
    }

    /**
     * Muestra el catálogo de zapatos publicados.
     * Método GET — accesible sin sesión.
     */
    @GetMapping("/catalogo")
    public String verCatalogo(Model modelo) {
        List<Producto> catalogo = productoServicio.listarPublicados();
        modelo.addAttribute("listaProductos", catalogo);
        modelo.addAttribute("titulo", "Catálogo de Zapatos");
        return "productos/catalogo"; // → templates/productos/catalogo.html
    }

    /**
     * Busca productos por nombre o marca.
     * Método GET con parámetro ?termino=...
     */
    @GetMapping("/catalogo/buscar")
    public String buscarProducto(@RequestParam(defaultValue = "") String termino, Model modelo) {
        List<Producto> resultados = productoServicio.buscar(termino);
        modelo.addAttribute("listaProductos", resultados);
        modelo.addAttribute("termino", termino);
        modelo.addAttribute("titulo", "Resultados para: " + termino);
        return "productos/catalogo";
    }

    /**
     * Muestra la ficha completa de un producto.
     * Método GET con variable de ruta {id}.
     */
    @GetMapping("/catalogo/ficha/{id}")
    public String verFicha(@PathVariable Integer id, Model modelo) {
        Optional<Producto> producto = productoServicio.buscarPorId(id);
        if (producto.isEmpty()) {
            return "redirect:/catalogo";
        }
        modelo.addAttribute("producto", producto.get());
        return "productos/ficha";
    }

    // ── Panel Vendedor ─────────────────────────────────────────

    /**
     * Lista los productos del vendedor en sesión.
     * Método GET — requiere rol VENDEDOR.
     */
    @GetMapping("/vendedor/productos")
    public String misProductos(Authentication auth, Model modelo) {
        Usuario vendedor = obtenerUsuarioActual(auth);
        List<Producto> misProductos = productoServicio.listarPorVendedor(vendedor);
        modelo.addAttribute("listaProductos", misProductos);
        return "productos/misProductos";
    }

    /**
     * Muestra formulario para publicar nuevo producto.
     * Método GET.
     */
    @GetMapping("/vendedor/productos/nuevo")
    public String formularioNuevo(Model modelo) {
        modelo.addAttribute("producto", new Producto());
        return "productos/formulario";
    }

    /**
     * Muestra formulario para editar un producto existente.
     * Método GET con variable de ruta {id}.
     */
    @GetMapping("/vendedor/productos/editar/{id}")
    public String formularioEditar(@PathVariable Integer id, Model modelo) {
        productoServicio.buscarPorId(id).ifPresent(p -> modelo.addAttribute("producto", p));
        return "productos/formulario";
    }

    /**
     * Guarda un producto nuevo o editado.
     * Método POST — valida con @Valid y BindingResult.
     */
    @PostMapping("/vendedor/productos/guardar")
    public String guardarProducto(@Valid @ModelAttribute("producto") Producto producto,
                                   BindingResult errores,
                                   Authentication auth,
                                   RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "productos/formulario";
        }

        Usuario vendedor = obtenerUsuarioActual(auth);

        if (producto.getIdProducto() == null) {
            // Nuevo producto
            producto.setVendedor(vendedor);
            productoServicio.publicar(producto);
            flash.addFlashAttribute("exito", "Producto enviado a moderación.");
        } else {
            // Actualización
            productoServicio.actualizar(producto);
            flash.addFlashAttribute("exito", "Producto actualizado correctamente.");
        }
        return "redirect:/vendedor/productos";
    }

    /**
     * Actualiza el stock de un producto.
     * Método POST — Caso de uso: Actualizar inventario (Vendedor).
     */
    @PostMapping("/vendedor/productos/stock")
    public String actualizarStock(@RequestParam Integer idProducto,
                                   @RequestParam Integer nuevoStock,
                                   RedirectAttributes flash) {
        productoServicio.actualizarStock(idProducto, nuevoStock);
        flash.addFlashAttribute("exito", "Stock actualizado correctamente.");
        return "redirect:/vendedor/productos";
    }

    /**
     * Elimina (lógicamente) un producto.
     * Método GET con variable de ruta.
     */
    @GetMapping("/vendedor/productos/eliminar/{id}")
    public String eliminarProducto(@PathVariable Integer id, RedirectAttributes flash) {
        productoServicio.eliminar(id);
        flash.addFlashAttribute("exito", "Producto eliminado.");
        return "redirect:/vendedor/productos";
    }

    // ── Panel Administrador ────────────────────────────────────

    /**
     * Lista todos los productos para moderación.
     * Método GET — requiere rol ADMINISTRADOR.
     */
    @GetMapping("/admin/productos")
    public String listarTodosAdmin(Model modelo) {
        modelo.addAttribute("listaProductos", productoServicio.listarTodos());
        return "productos/adminProductos";
    }

    /**
     * Cambia el estado de moderación de un producto.
     * Método POST — Aprobar/Rechazar (Administrador).
     */
    @PostMapping("/admin/productos/estado")
    public String actualizarEstado(@RequestParam Integer idProducto,
                                    @RequestParam String nuevoEstado,
                                    RedirectAttributes flash) {
        productoServicio.actualizarEstado(idProducto, nuevoEstado);
        flash.addFlashAttribute("exito", "Estado actualizado a: " + nuevoEstado);
        return "redirect:/admin/productos";
    }

    // ── Utilidad privada ───────────────────────────────────────

    /**
     * Obtiene el usuario en sesión a partir del objeto Authentication.
     *
     * @param auth objeto de autenticación de Spring Security
     * @return entidad Usuario del usuario autenticado
     */
    private Usuario obtenerUsuarioActual(Authentication auth) {
        return usuarioServicio.buscarPorCorreo(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
