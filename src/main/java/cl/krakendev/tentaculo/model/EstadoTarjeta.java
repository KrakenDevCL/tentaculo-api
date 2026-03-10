package cl.krakendev.tentaculo.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
 * Entidad que representa el estado de pago del ciclo de facturación
 * mensual de una tarjeta de crédito específica.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "estado_tarjetas", uniqueConstraints = @UniqueConstraint(name = "uk_estado_tarjeta_mes", columnNames = {
        "tarjeta_id", "mes", "anio" }))
public class EstadoTarjeta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarjeta_id", nullable = false)
    @NotNull
    @JsonIgnore
    private Tarjeta tarjeta;

    @Column(nullable = false)
    @NotNull
    private Integer mes;

    @Column(nullable = false)
    @NotNull
    private Integer anio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    @Builder.Default
    private EstadoPago estado = EstadoPago.PENDIENTE;

    @CreationTimestamp
    private LocalDateTime creadoEn;

    public enum EstadoPago {
        PAGADO,
        PENDIENTE
    }
}
