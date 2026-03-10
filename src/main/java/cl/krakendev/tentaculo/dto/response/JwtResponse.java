package cl.krakendev.tentaculo.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO que encapsula la respuesta tras una autenticación exitosa.
 * Incluye el token JWT y datos básicos del usuario para la sesión en el
 * cliente.
 */
@Getter
@Setter
@NoArgsConstructor
public class JwtResponse {

    /**
     * Token de acceso generado por el servidor.
     */
    private String token;

    /**
     * Tipo de token (estándar Bearer).
     */
    private String tipo = "Bearer";

    /**
     * ID único del usuario autenticado.
     */
    private Long id;

    /**
     * Correo electrónico del usuario.
     */
    private String email;

    /**
     * Nombre del usuario para mostrar en la interfaz.
     */
    private String nombre;

    /**
     * Límite de presupuesto mensual configurado por el usuario.
     * Devuelto en el token para inicializar el estado del cliente en el frontend
     * y evitar llamadas extra a la API al inicio.
     */
    private Double presupuestoMensual;

    /**
     * Saldo estimado ingresado por el usuario.
     * Utilizado para sincronizar métricas financieras iniciales en la interfaz.
     */
    private Double saldoEstimado;

    /**
     * Constructor para inicializar una respuesta JWT completa.
     * 
     * @param token              Token de acceso.
     * @param id                 ID del usuario.
     * @param email              Email del usuario.
     * @param nombre             Nombre del usuario.
     * @param presupuestoMensual Límite de presupuesto mensual.
     * @param saldoEstimado      Saldo estimado del usuario.
     */
    public JwtResponse(String token, Long id, String email, String nombre, Double presupuestoMensual,
            Double saldoEstimado) {
        this.token = token;
        this.tipo = "Bearer";
        this.id = id;
        this.email = email;
        this.nombre = nombre;
        this.presupuestoMensual = presupuestoMensual;
        this.saldoEstimado = saldoEstimado;
    }
}
