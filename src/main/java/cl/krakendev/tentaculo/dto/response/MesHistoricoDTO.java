package cl.krakendev.tentaculo.dto.response;

import lombok.Builder;
import lombok.Data;

/**
 * DTO que representa el resumen financiero de un mes específico para
 * visualización histórica.
 * Facilita la generación de gráficos comparativos entre servicios (tentáculos)
 * y tarjetas.
 */
@Data
@Builder
public class MesHistoricoDTO {
    /**
     * Nombre abreviado del mes (ej: "Ene", "Feb").
     */
    private String mes;

    /**
     * Total acumulado de gastos en servicios básicos para el mes.
     */
    private Double tentaculos;

    /**
     * Total acumulado de cuotas de tarjetas de crédito para el mes.
     */
    private Double tarjetas;

    /**
     * Suma total de gastos (servicios + tarjetas) para el período.
     */
    private Double total;
}