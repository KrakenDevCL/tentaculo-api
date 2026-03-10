package cl.krakendev.tentaculo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO que representa el resumen financiero mensual para el Dashboard.
 * Contiene los totales consolidados de servicios y tarjetas de crédito,
 * así como indicadores de estado de pagos.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumenMensualDTO {

    /**
     * Suma total de los gastos proyectados para el mes (servicios + cuotas de
     * tarjetas).
     */
    private Double totalMes;

    /**
     * Suma total de los montos de servicios registrados para el período.
     */
    private Double totalServicios;

    /**
     * Suma total de las cuotas de tarjetas de crédito con vencimiento en el
     * período.
     */
    private Double totalTarjetas;

    /**
     * Cantidad de servicios que se encuentran en estado PENDIENTE de pago.
     */
    private Integer serviciosPendientes;
}
