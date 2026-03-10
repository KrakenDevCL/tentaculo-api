package cl.krakendev.tentaculo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO (Data Transfer Object) para la creación y actualización de servicios.
 * <p>
 * Esta clase encapsula los datos necesarios para registrar o modificar un
 * servicio,
 * incluyendo validaciones para garantizar la integridad de los datos.
 * </p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServicioRequest {

    /**
     * Nombre descriptivo del servicio.
     * <p>
     * Se utiliza para identificar el servicio en la interfaz de usuario.
     * Es obligatorio.
     * </p>
     */
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    /**
     * Categoría a la que pertenece el servicio (ej. Hogar, Entretenimiento).
     * <p>
     * Permite agrupar los gastos. Es obligatoria.
     * </p>
     */
    @NotBlank(message = "La categoría es obligatoria")
    private String categoria;

    /**
     * Monto del servicio.
     * <p>
     * Representa el costo o valor a pagar. Debe ser un valor positivo y es
     * obligatorio.
     * </p>
     */
    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser positivo")
    private Double monto;

    /**
     * Día del mes en que vence el servicio.
     * <p>
     * Utilizado para calcular alertas de vencimiento. Debe estar entre 1 y 31
     * (inclusive).
     * </p>
     */
    @NotNull(message = "El día de vencimiento es obligatorio")
    @Min(value = 1, message = "El día mínimo es 1")
    @Max(value = 31, message = "El día máximo es 31")
    private Integer diaVencimiento;

    /**
     * Mes al que corresponde el servicio.
     * <p>
     * Representado numéricamente del 1 (Enero) al 12 (Diciembre).
     * </p>
     */
    @NotNull(message = "El mes es obligatorio")
    @Min(value = 1, message = "El mes mínimo es 1")
    @Max(value = 12, message = "El mes máximo es 12")
    private Integer mes;

    /**
     * Año al que corresponde el servicio.
     * <p>
     * Debe ser igual o posterior a 2020.
     * </p>
     */
    @NotNull(message = "El año es obligatorio")
    @Min(value = 2020, message = "El año mínimo es 2020")
    private Integer anio;
}
