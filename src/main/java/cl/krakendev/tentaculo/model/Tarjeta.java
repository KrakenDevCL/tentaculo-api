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
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa una tarjeta bancaria (crédito o débito) de un usuario.
 * Almacena información sobre la institución, fechas de cierre/pago y
 * preferencias visuales para la interfaz.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "tarjetas")
public class Tarjeta {

    /**
     * Identificador único autoincremental de la tarjeta.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre del banco o institución financiera emisora (ej: Banco de Chile,
     * Santander).
     */
    @Column(nullable = false)
    @NotNull
    private String banco;

    /**
     * Nombre personalizado de la tarjeta (ej: Visa Black, Débito Principal).
     */
    @Column(nullable = false)
    @NotNull
    private String nombre;

    /**
     * Tipo de tarjeta: CREDITO o DEBITO. Por defecto es CREDITO.
     */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private TipoTarjeta tipo = TipoTarjeta.CREDITO;

    /**
     * Límite de crédito disponible (solo aplica para tarjetas de crédito).
     */
    private Double limite;

    /**
     * Día del mes en que cierra el periodo de facturación.
     */
    @Column(nullable = false)
    @NotNull
    private Integer diaCierre;

    /**
     * Día del mes en que vence el pago de la tarjeta.
     */
    @Column(nullable = false)
    @NotNull
    private Integer diaPago;

    /**
     * Color hexadecimal inicial para el gradiente representativo en la UI.
     */
    @Column(nullable = false)
    @NotNull
    private String colorInicio;

    /**
     * Color hexadecimal final para el gradiente representativo en la UI.
     */
    @Column(nullable = false)
    @NotNull
    private String colorFin;

    /**
     * Nombre o identificador del icono representativo para la UI.
     */
    @Column(nullable = false)
    @NotNull
    private String icono;

    /**
     * Fecha y hora de creación del registro. Gestionado automáticamente.
     */
    @CreationTimestamp
    private LocalDateTime creadoEn;

    /**
     * Usuario propietario de esta tarjeta.
     * La carga es diferida (LAZY) por rendimiento.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull
    @JsonIgnore
    private Usuario usuario;

    /**
     * Define las categorías de tarjetas soportadas por el sistema.
     */
    public enum TipoTarjeta {
        /** Tarjeta con línea de crédito y facturación mensual. */
        CREDITO,
        /** Tarjeta vinculada directamente al saldo de una cuenta. */
        DEBITO
    }

    /**
     * Los últimos 4 dígitos del número de la tarjeta para fines de identificación.
     */
    @Column(name = "ultimos_digitos", length = 4)
    private String ultimosDigitos;

    /**
     * Fecha de vencimiento de la tarjeta en formato MM/YY.
     */
    @Column(name = "fecha_vencimiento", length = 5)
    private String fechaVencimiento;
}
