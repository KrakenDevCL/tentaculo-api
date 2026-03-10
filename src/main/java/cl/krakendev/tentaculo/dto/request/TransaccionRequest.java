package cl.krakendev.tentaculo.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO que representa una solicitud para crear o actualizar una transacción.
 * Contiene la información necesaria para procesar un movimiento financiero,
 * incluyendo descripción, monto, cuotas y fecha.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransaccionRequest {
    /**
     * Descripción detallada de la transacción.
     * Obligatorio y no puede estar en blanco.
     */
    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;
    /**
     * Monto total de la transacción.
     * Obligatorio. Puede ser negativo para representar un abono o devolución.
     */
    @NotNull(message = "El monto total es obligatorio")
    private Double montoTotal;
    /**
     * Cantidad de cuotas en las que se divide la transacción.
     * Obligatorio y debe ser al menos 1.
     */
    @NotNull(message = "El número de cuotas es obligatorio")
    @Min(value = 1, message = "El número de cuotas debe ser al menos 1")
    private Integer cuotas;
    /**
     * Fecha en la que se realizó la transacción.
     * Obligatorio.
     */
    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;
    /**
     * Categoría a la que pertenece la transacción (opcional).
     * Ejemplo: Alimentación, Transporte, Salud, etc.
     */
    private String categoria;

    /**
     * Mes de inicio para la generación del calendario de cuotas (1-12).
     */
    private Integer mesInicio;

    /**
     * Año de inicio para la generación del calendario de cuotas.
     */
    private Integer anioInicio;
}
