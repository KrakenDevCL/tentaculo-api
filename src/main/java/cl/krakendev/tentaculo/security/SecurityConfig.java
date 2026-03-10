package cl.krakendev.tentaculo.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración principal de seguridad de Spring Security para la aplicación.
 * <p>
 * Esta clase centraliza la configuración de seguridad, estableciendo un modelo
 * de autenticación y autorización basado en tokens JWT (JSON Web Tokens).
 * Se configura la aplicación para ser completamente apátrida (stateless),
 * eliminando la dependencia de sesiones de servidor tradicionales y utilizando
 * {@link JwtAuthenticationFilter} para validar la identidad en cada petición.
 * </p>
 * 
 * @author KrakenDev
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Filtro personalizado para la validación de tokens JWT en las solicitudes
     * entrantes.
     */
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Configura la cadena de filtros de seguridad (Security Filter Chain).
     * Establece las directivas de seguridad para las peticiones HTTP, incluyendo
     * CORS, CSRF, reglas de autorización y gestión de sesiones sin estado.
     *
     * @param http Configuración de seguridad HTTP.
     * @return {@link SecurityFilterChain} configurado.
     * @throws Exception Si ocurre un error durante la configuración.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Configuración de CORS con valores predeterminados
                .cors(org.springframework.security.config.Customizer.withDefaults())

                // Desactivación de CSRF para arquitecturas basadas en tokens JWT
                .csrf(csrf -> csrf.disable())

                // Definición de reglas de acceso a endpoints
                .authorizeHttpRequests(auth -> auth
                        // Permitir acceso público a autenticación y gestión de errores
                        .requestMatchers("/api/auth/**", "/error").permitAll()
                        // Requerir autenticación para cualquier otro endpoint
                        .anyRequest().authenticated())

                // Configuración de política de sesión sin estado (Stateless)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Inserción del filtro JWT antes de la autenticación estándar de Spring
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Define el bean para el codificador de contraseñas de la aplicación.
     * <p>
     * Utiliza el algoritmo BCrypt para realizar el hashing de contraseñas de forma
     * segura,
     * incorporando un "salt" aleatorio para prevenir ataques de diccionario y
     * tablas arcoíris.
     * </p>
     *
     * @return Una instancia de {@link BCryptPasswordEncoder}.
     */
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Expone el gestor de autenticación (AuthenticationManager) predeterminado de
     * Spring Security.
     * <p>
     * Este componente es esencial para procesar las solicitudes de autenticación
     * (login),
     * delegando la validación de credenciales al proveedor configurado.
     * </p>
     *
     * @param config La configuración de autenticación global de Spring.
     * @return El {@link AuthenticationManager} configurado.
     * @throws Exception Si ocurre un error al obtener el manager desde la
     *                   configuración.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Define la configuración global de CORS (Cross-Origin Resource Sharing).
     * Establece las políticas de acceso para permitir la interoperabilidad con el
     * frontend desarrollado en React (Vite).
     *
     * @return Una fuente de configuración basada en URL con las reglas aplicadas.
     */
    @Bean
    public org.springframework.web.cors.UrlBasedCorsConfigurationSource corsConfigurationSource() {
        org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();

        // Configuración de orígenes permitidos (Entorno de desarrollo React/Vite)
        configuration.setAllowedOrigins(java.util.Arrays.asList("http://localhost:5173"));

        // Métodos HTTP permitidos para la API
        configuration.setAllowedMethods(java.util.Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Cabeceras permitidas en las solicitudes entrantes
        configuration.setAllowedHeaders(java.util.Arrays.asList("Authorization", "Content-Type"));

        // Habilitación del envío de credenciales (cookies, auth headers)
        configuration.setAllowCredentials(true);

        org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();

        // Aplicación de la configuración de forma global a todos los endpoints
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
