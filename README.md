<<<<<<< HEAD
# GA7-220501096-AA3-EV01 — Tienda de Zapatos (Spring Boot)

## Información del Proyecto
**Programa:** Análisis y Desarrollo de Software — SENA  
**Evidencia:** GA7-220501096-AA3-EV01  
**Autores:** Kevin Armando Escobar · Neyly Danelly Mendez  
**Tutor:** Bibiana Lysve Arias Tapias | **Ciudad:** Cali  
**Framework:** Spring Boot 3.2 | Spring MVC | Spring Data JPA | Spring Security | Thymeleaf  

## 🔗 Repositorio
> **https://github.com/escobar7k/ADSO**

---

## Framework Utilizado: Spring Boot

| Módulo Spring         | Función                                              |
|-----------------------|------------------------------------------------------|
| **Spring Boot**       | Configuración automática, Tomcat embebido            |
| **Spring MVC**        | Controladores web (@Controller, @GetMapping, @PostMapping) |
| **Spring Data JPA**   | CRUD automático sin SQL (repositorios JPA)           |
| **Spring Security**   | Autenticación por roles (COMPRADOR/VENDEDOR/ADMIN)   |
| **Thymeleaf**         | Motor de plantillas HTML con expresiones dinámicas   |
| **Hibernate**         | ORM — mapeo de entidades a tablas MySQL              |
| **Lombok**            | Reduce código repetitivo (@Data, @NoArgsConstructor) |
| **Bean Validation**   | Validación de formularios (@NotBlank, @Email, @Min)  |

---

## Estructura del Proyecto

```
tienda_spring/
├── pom.xml                                      ← Dependencias Maven
├── src/main/
│   ├── java/com/sena/tiendazapatos/
│   │   ├── TiendaZapatosApplication.java        ← Punto de entrada @SpringBootApplication
│   │   ├── modelo/
│   │   │   ├── Usuario.java                     ← Entidad JPA + roles
│   │   │   ├── Producto.java                    ← Entidad JPA (zapatos)
│   │   │   └── Pedido.java                      ← Entidad JPA (órdenes)
│   │   ├── repositorio/
│   │   │   ├── UsuarioRepositorio.java           ← JpaRepository CRUD automático
│   │   │   ├── ProductoRepositorio.java          ← + consultas JPQL personalizadas
│   │   │   └── PedidoRepositorio.java
│   │   ├── servicio/
│   │   │   ├── UsuarioServicio.java              ← Lógica + Spring Security UserDetailsService
│   │   │   ├── ProductoServicio.java             ← Lógica de negocio
│   │   │   └── PedidoServicio.java
│   │   └── controlador/
│   │       ├── SeguridadConfig.java              ← Configuración Spring Security
│   │       ├── ProductoControlador.java          ← @Controller rutas de productos
│   │       └── UsuarioControlador.java           ← @Controller usuarios y pedidos
│   └── resources/
│       ├── application.properties               ← Configuración BD, puerto, Thymeleaf
│       ├── templates/
│       │   ├── usuarios/login.html              ← Thymeleaf login
│       │   ├── usuarios/registro.html
│       │   ├── usuarios/gestion.html
│       │   ├── productos/catalogo.html          ← Catálogo con búsqueda
│       │   ├── productos/ficha.html
│       │   ├── productos/formulario.html
│       │   ├── productos/misProductos.html
│       │   └── pedidos/historial.html
│       └── static/css/estilos.css
└── sql/base_datos.sql
```

---

## Cómo Ejecutar

### Prerrequisitos
- Java 17+
- Maven 3.8+
- MySQL 8.x

### Pasos
```bash
# 1. Crear la base de datos
mysql -u root -p < sql/base_datos.sql

# 2. Configurar credenciales en src/main/resources/application.properties
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña

# 3. Compilar y ejecutar con Maven
mvn spring-boot:run

# 4. Abrir en el navegador
http://localhost:8080/tienda
```

### Cuentas de prueba
| Correo                      | Clave | Rol           |
|-----------------------------|-------|---------------|
| admin@tiendazapatos.com     | 1234  | ADMINISTRADOR |
| vendedor@tiendazapatos.com  | 1234  | VENDEDOR      |
| maria@correo.com            | 1234  | COMPRADOR     |

---

## Subir al repositorio
```bash
git add .
git commit -m "feat: GA7-220501096-AA3-EV01 - Spring Boot MVC JPA Security Thymeleaf"
git push origin main
```
=======
# ADSO
>>>>>>> 7ee85655babfb327c955010b9827af580be5baba
