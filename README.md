# Tentáculo API 🐙

Bienvenido a la **Tentáculo API**, el motor de backend que impulsa la gestión financiera de Tentáculo APP. Esta API está diseñada para centralizar, proyectar y gestionar gastos mensuales, servicios básicos y transacciones con tarjetas de crédito de forma eficiente y segura.

## 🚀 Características Principales

- **Gestión de Servicios**: Seguimiento detallado de gastos mensuales (Netflix, Luz, Agua, etc.) con estados de pago.
- **Control de Tarjetas de Crédito**: Gestión de múltiples tarjetas con configuración de días de cierre y pago.
- **Gestión de Perfil de Usuario**: Personalización del perfil, estableciendo **presupuesto mensual** y **metas de ahorro** persistidas.
- **Transacciones Automáticas**: Registro de compras con cálculo automático de cuotas y redondeo según la Ley N° 20.956 (Chile).
- **Dashboard Financiero**: Resúmenes mensuales automáticos e histórico comparativo de los últimos 5 meses.
- **Seguridad Robusta**: Autenticación y autorización basada en **JWT (JSON Web Tokens)**.
- **Arquitectura Limpia**: Implementada bajo principios **SOLID** para asegurar escalabilidad y mantenibilidad.

## 🛠️ Stack Tecnológico

- **Lenguaje**: Java 17
- **Framework**: Spring Boot 3.5.10
- **Persistencia**: Spring Data JPA (Hibernate)
- **Base de Datos**: PostgreSQL
- **Seguridad**: Spring Security + JWT (jjwt)
- **Documentación**: Springdoc OpenAPI (Swagger UI)
- **Productividad**: Lombok

## ⚙️ Configuración y Ejecución

### Requisitos Previos

- JDK 17 o superior.
- Maven 3.x.
- PostgreSQL 14 o superior.

### Instalación

1. Clona el repositorio:
   ```bash
   git clone https://github.com/tu-usuario/tentaculo-api.git
   cd tentaculo-api
   ```

2. Configura la base de datos en `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/tentaculo_bd
   spring.datasource.username=tu_usuario
   spring.datasource.password=tu_contraseña
   ```

3. Instala las dependencias y compila el proyecto:
   ```bash
   mvn clean install
   ```

4. Ejecuta la aplicación:
   ```bash
   mvn spring-boot:run
   ```

La API estará disponible en `http://localhost:8080`.

## 📖 Documentación de la API

Una vez que la aplicación esté en marcha, puedes acceder a la documentación interactiva de Swagger UI en:

👉 `http://localhost:8080/swagger-ui.html`

Aquí podrás probar todos los endpoints disponibles para transacciones, tarjetas, servicios y resúmenes del dashboard.

## 🛡️ Principios de Diseño

Este proyecto fue desarrollado siguiendo los principios **SOLID**:
- **Responsabilidad Única**: Servicios dedicados exclusivamente a una lógica de dominio (ej: `TransaccionService`, `ResumenService`).
- **Abierto/Cerrado**: Arquitectura basada en interfaces y componentes extensibles.
- **Inversión de Dependencias**: Uso intensivo de inyección de dependencias de Spring.

---

Desarrollado con ❤️ por el equipo de **KrakenDevCL**.
