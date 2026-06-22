package com.sena.tiendazapatos.controlador;

import com.sena.tiendazapatos.servicio.UsuarioServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Clase SeguridadConfig
 *
 * Configura Spring Security para la aplicación:
 * - Rutas públicas y protegidas por rol
 * - Formulario de login personalizado
 * - Cifrado BCrypt para contraseñas
 *
 * @author Kevin Armando Escobar, Neyly Danelly Mendez
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Autowired
    private UsuarioServicio usuarioServicio;

    /**
     * Bean para cifrar contraseñas con BCrypt.
     * Se usa al registrar usuarios y al verificar credenciales.
     */
    @Bean
    public BCryptPasswordEncoder encriptador() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Proveedor de autenticación que usa nuestro UsuarioServicio
     * y el encriptador BCrypt.
     */
    @Bean
    public DaoAuthenticationProvider proveedorAutenticacion() {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider();
        proveedor.setUserDetailsService(usuarioServicio);
        proveedor.setPasswordEncoder(encriptador());
        return proveedor;
    }

    /**
     * Configura las reglas de seguridad HTTP:
     * - Rutas públicas (catálogo, login, registro, css)
     * - Rutas protegidas por rol
     * - Formulario de login y logout personalizados
     */
    @Bean
    public SecurityFilterChain cadenaFiltros(HttpSecurity http) throws Exception {
        http
            .authenticationProvider(proveedorAutenticacion())
            .authorizeHttpRequests(rutas -> rutas
                // Rutas públicas — accesibles sin sesión
                .requestMatchers("/css/**", "/js/**", "/img/**").permitAll()
                .requestMatchers("/", "/catalogo", "/catalogo/buscar", "/catalogo/ficha/**").permitAll()
                .requestMatchers("/registro", "/login").permitAll()

                // Rutas solo para ADMINISTRADOR
                .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")

                // Rutas solo para VENDEDOR
                .requestMatchers("/vendedor/**").hasRole("VENDEDOR")

                // Rutas para COMPRADOR
                .requestMatchers("/pedidos/**").hasRole("COMPRADOR")

                // Cualquier otra ruta requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                // Página de login personalizada (Thymeleaf)
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
                // Redirige según el rol después del login
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .permitAll()
            );

        return http.build();
    }
}
