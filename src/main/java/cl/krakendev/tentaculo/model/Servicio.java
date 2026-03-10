package cl.krakendev.tentaculo.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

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
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Entidad que representa un servicio o gasto mensual de un usuario.
 * Permite realizar el seguimiento de los pagos, fechas de vencimiento
 * y montos asociados a cada servicio.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "servicios")
public class Servicio {

    /**
     * Identificador único autoincremental del servicio.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre descriptivo del servicio (ej: Netflix, Electricidad).
     */
    @Column(nullable = false)
    @NotNull
    private String nombre;

    /**
     * Categoría a la que pertenece el servicio para fines de clasificación y
     * reportes.
     */
    @Column(nullable = false)
    @NotNull
    private String categoria;

    /**
     * Monto o costo del servicio.
     */
    @Column(nullable = false)
    @NotNull
    private Double monto;

    /**
     * Día del mes en que vence el pago del servicio.
     */
    @Column(nullable = false)
    @NotNull
    private Integer diaVencimiento;

    /**
     * Estado actual del pago del servicio. Por defecto es PENDIENTE.
     */
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private EstadoServicio estado = EstadoServicio.PENDIENTE;

    /**
     * Mes al que corresponde el registro del servicio (1-12).
     */
    @Column(nullable = false)
    @NotNull
    private Integer mes;

    /**
     * Año al que corresponde el registro del servicio.
     */
    @Column(nullable = false)
    @NotNull
    private Integer anio;

    /**
     * Fecha y hora de creación del registro. Gestionado automáticamente.
     */
    @CreationTimestamp
    private LocalDateTime creadoEn;

    /**
     * Usuario propietario de este registro de servicio.
     * La carga es diferida (LAZY) por rendimiento.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    @NotNull
    @JsonIgnore
    private Usuario usuario;

    /**
     * Posibles estados de un servicio dentro del sistema.
     */
    public enum EstadoServicio {
        /** El servicio ya ha sido pagado. */
        PAGADO,
        /** El servicio aún no ha sido pagado. */
        PENDIENTE
    }
}
