package cl.krakendev.tentaculo.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa una cuota individual de una transacción.
 * Permite realizar el seguimiento del pago y la distribución temporal
 * de los montos de una compra en cuotas.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "cuotas", uniqueConstraints = @UniqueConstraint(name = "uk_cuota_transaccion_mes", columnNames = {
        "transaccion_id", "mes", "anio" }))
public class Cuota {

    /**
     * Identificador único de la cuota.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Número correlativo de la cuota (ej: 1, 2, 3).
     */
    @Column(nullable = false)
    @NotNull
    private Integer numeroCuota;

    /**
     * Cantidad total de cuotas que componen el plan original.
     */
    @Column(nullable = false)
    @NotNull
    private Integer totalCuotas;

    /**
     * Monto específico a pagar en esta cuota.
     */
    @Column(nullable = false)
    @NotNull
    private Double monto;

    /**
     * Mes de facturación o cobro de la cuota (1-12).
     */
    @Column(nullable = false)
    @NotNull
    private Integer mes;

    /**
     * Año de facturación o cobro de la cuota.
     */
    @Column(nullable = false)
    @NotNull
    private Integer anio;

    /**
     * Estado del pago. Indica si la cuota ya fue cobrada/pagada.
     */
    @Column(nullable = false)
    @NotNull
    @Builder.Default
    private Boolean pagada = false;

    /**
     * Fecha y hora técnica de registro de la cuota.
     */
    @CreationTimestamp
    private LocalDateTime creadoEn;

    /**
     * Transacción madre a la que pertenece esta cuota.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaccion_id", nullable = false)
    private Transaccion transaccion;

}
