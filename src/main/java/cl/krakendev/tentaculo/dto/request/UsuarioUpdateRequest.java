package cl.krakendev.tentaculo.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO (Data Transfer Object) que encapsula de forma segura los campos editables
 * del perfil de un usuario desde la aplicación cliente.
 * Las anotaciones de validación aseguran la integridad inicial de los datos.
 */
@Getter
@Setter
@NoArgsConstructor
public class UsuarioUpdateRequest {

    /**
     * Nombre completo del usuario.
     */
    @NotNull
    private String nombre;

    /**
     * Límite de presupuesto mensual objetivo del usuario para el control de gastos.
     * Es un parámetro útil para sincronizar y visualizar el estado en el dashboard
     * financiero.
     */
    private Double presupuestoMensual;

    /**
     * Saldo estimado ingresado por el usuario.
     * Representa la liquidez real que el usuario declara tener disponible.
     */
    private Double saldoEstimado;
}
