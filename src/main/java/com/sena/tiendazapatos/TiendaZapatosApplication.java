package com.sena.tiendazapatos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase TiendaZapatosApplication
 *
 * Punto de entrada principal de la aplicación Spring Boot.
 * Framework: Spring Boot 3.2 con Spring MVC, Spring Data JPA,
 *            Spring Security y Thymeleaf.
 *
 * GA7-220501096-AA3-EV01
 * Autores: Kevin Armando Escobar, Neyly Danelly Mendez
 * Programa: Análisis y Desarrollo de Software — SENA
 * Ciudad: Cali
 *
 * @version 1.0
 */
@SpringBootApplication
public class TiendaZapatosApplication {

    /**
     * Método main — inicia el contenedor Spring Boot con Tomcat embebido.
     * Acceder en: http://localhost:8080/tienda
     *
     * @param args argumentos de línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(TiendaZapatosApplication.class, args);
    }
}
