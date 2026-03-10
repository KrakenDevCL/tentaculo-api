package cl.krakendev.tentaculo.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

/**
 * Clase de utilidad para la gestión de tokens JWT (JSON Web Tokens).
 * Proporciona métodos para generar, validar y extraer información de tokens
 * utilizando el algoritmo de firma HMAC SHA-256.
 */
@Component
public class JwtUtil {

    /**
     * Clave secreta utilizada para la firma de los tokens.
     * Debe ser una cadena codificada en Base64 de al menos 256 bits para HS256.
     */
    @Value("${app.jwt.secret}")
    private String secretKey;

    /**
     * Tiempo de expiración del token en milisegundos.
     */
    @Value("${app.jwt.expiration}")
    private long expirationMs;

    /**
     * Genera un token JWT para un email de usuario específico.
     *
     * @param email El email del usuario que se incluirá como el claim "sub"
     *              (subject).
     * @return Una cadena JWT firmada.
     */
    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email) // el "dueño" del token
                .setIssuedAt(new Date()) // cuándo se creó
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs)) // cuándo expira
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // firma con la clave secreta
                .compact();
    }

    /**
     * Extrae el email del usuario de un token JWT dado.
     *
     * @param token La cadena JWT.
     * @return El subject (email) contenido en el token.
     */
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    /**
     * Valida la integridad y la expiración de un token JWT.
     *
     * @param token La cadena JWT a validar.
     * @return true si el token es válido y no ha expirado, false en caso contrario.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token); // si no lanza excepción, es válido
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false; // firma inválida o token expirado
        }
    }

    // ── Métodos privados helper ──

    /**
     * Parsea el token JWT para extraer todos sus claims.
     *
     * @param token La cadena JWT.
     * @return El objeto Claims que contiene todos los datos del token.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) // usa la misma clave para verificar
                .build()
                .parseClaimsJws(token) // valida y parsea
                .getBody(); // obtiene los datos
    }

    /**
     * Decodifica la clave secreta y devuelve un objeto Key apto para la firma
     * HS256.
     *
     * @return El objeto Key para firmar.
     */
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
