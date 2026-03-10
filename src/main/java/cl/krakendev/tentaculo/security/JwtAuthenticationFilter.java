package cl.krakendev.tentaculo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.repository.UsuarioRepository;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Filtro de autenticación JWT que se ejecuta para cada petición HTTP.
 * <p>
 * Este filtro intercepta todas las solicitudes entrantes y comprueba la
 * presencia de un token
 * JWT válido en el encabezado 'Authorization'. Si el token es válido, establece
 * la
 * autenticación en el contexto de seguridad de Spring.
 * </p>
 * 
 * Se utiliza {@link OncePerRequestFilter} para garantizar una única ejecución
 * por cada solicitud.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    /**
     * Utilidad para la gestión, validación y extracción de datos de tokens JWT.
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Repositorio para acceder a los datos de los usuarios y validar su existencia.
     */
    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Filtra cada solicitud HTTP para procesar la autenticación basada en JWT.
     * 
     * @param request     El objeto HttpServletRequest que contiene la solicitud del
     *                    cliente.
     * @param response    El objeto HttpServletResponse para enviar la respuesta al
     *                    cliente.
     * @param filterChain La cadena de filtros para continuar con el procesamiento.
     * @throws ServletException Si ocurre un error específico del servlet.
     * @throws IOException      Si ocurre un error de entrada/salida.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Extracción del encabezado de autorización
        String authHeader = request.getHeader("Authorization");

        // Validación de la presencia y formato del token (Bearer)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // Extracción del email y validación de autenticación previa en el contexto
            String email = jwtUtil.extractEmail(token);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

                // Validación de integridad del token con los datos del usuario persistido
                if (usuario != null && jwtUtil.validateToken(token)) {
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            usuario, null, new ArrayList<>());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            // Si el token es inválido, expirado o malformado, se captura la excepción para
            // permitir que la cadena de filtros continúe. Spring Security se encargará
            // de denegar el acceso (403 Forbidden) en los endpoints protegidos.
            System.out.println("Error de autenticación JWT: " + e.getMessage());
        }

        // Continuación de la cadena de filtros
        filterChain.doFilter(request, response);
    }
}
