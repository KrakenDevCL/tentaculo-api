package cl.krakendev.tentaculo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO (Data Transfer Object) utilizado para capturar la solicitud de creación
 * de una nueva {@link cl.krakendev.tentaculo.model.Tarjeta}.
 * Contiene todas las validaciones necesarias para garantizar la integridad de
 * los datos de entrada.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TarjetaRequest {

    /**
     * Nombre de la institución financiera o banco emisor (obligatorio).
     */
    @NotBlank(message = "El banco es obligatorio")
    private String banco;

    /**
     * Nombre descriptivo de la tarjeta asignado por el usuario (obligatorio).
     */
    @NotBlank(message = "El nombre de la tarjeta es obligatorio")
    private String nombre;

    /**
     * Tipo de tarjeta: "CREDITO" o "DEBITO" (obligatorio).
     * Se espera que coincida con los valores del enum
     * {@link cl.krakendev.tentaculo.model.Tarjeta.TipoTarjeta}.
     */
    @NotBlank(message = "El tipo de tarjeta es obligatorio")
    private String tipo; // Esperaremos "CREDITO" o "DEBITO"

    /**
     * Límite de crédito de la tarjeta.
     * Opcional, ya que las tarjetas de débito no poseen límite de crédito.
     */
    // El límite no tiene @NotNull porque las de DÉBITO no tienen límite
    private Double limite;

    /**
     * Día del mes en que finaliza el periodo de facturación (cierre).
     * Debe ser un valor entre 1 y 31 (obligatorio).
     */
    @NotNull(message = "El día de cierre es obligatorio")
    @Min(value = 1, message = "El día mínimo es 1")
    @Max(value = 31, message = "El día máximo es 31")
    private Integer diaCierre;

    /**
     * Día del mes en que se debe realizar el pago.
     * Debe ser un valor entre 1 y 31 (obligatorio).
     */
    @NotNull(message = "El día de pago es obligatorio")
    @Min(value = 1, message = "El día mínimo es 1")
    @Max(value = 31, message = "El día máximo es 31")
    private Integer diaPago;

    /**
     * Código de color hexadecimal inicial para la representación visual (gradiente)
     * de la tarjeta (obligatorio).
     */
    @NotBlank(message = "El color de inicio es obligatorio")
    private String colorInicio;

    /**
     * Código de color hexadecimal final para la representación visual (gradiente)
     * de la tarjeta (obligatorio).
     */
    @NotBlank(message = "El color de fin es obligatorio")
    private String colorFin;

    /**
     * Identificador del icono asociado a la tarjeta para su visualización en la UI
     * (obligatorio).
     */
    @NotBlank(message = "El ícono es obligatorio")
    private String icono;

    /**
     * Los últimos 4 dígitos visibles de la tarjeta.
     */
    private String ultimosDigitos;

    /**
     * Fecha de vencimiento de la tarjeta (ej: 12/28).
     */
    private String fechaVencimiento;
}
