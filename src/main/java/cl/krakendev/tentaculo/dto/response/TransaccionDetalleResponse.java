package cl.krakendev.tentaculo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para representar el detalle de una transacción incluyendo el estado de
 * pago
 * de la cuota correspondiente al periodo consultado.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransaccionDetalleResponse {
    private Long id;
    private String descripcion;
    private LocalDate fecha;
    private Integer cuotas;
    private Double montoTotal;
    private Double montoCuota;
    /**
     * Indica si la cuota específica del mes/año consultado ya está pagada.
     */
    private Boolean cuotaPagada;
    private Integer numeroCuota;
}
