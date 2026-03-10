package cl.krakendev.tentaculo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa una transacción financiera asociada a una tarjeta.
 * Almacena detalles sobre el gasto, la categorización, el plan de cuotas
 * y montos calculados.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "transacciones")
public class Transaccion {

    /**
     * Identificador único de la transacción.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Descripción breve del gasto (ej: "Súpermercado", "Netflix").
     */
    @Column(nullable = false)
    @NotNull
    private String descripcion;

    /**
     * Fecha en la que se realizó la compra o gasto.
     */
    @Column(nullable = false)
    @NotNull
    private LocalDate fecha;

    /**
     * Categoría opcional para agrupar gastos (ej: Alimentación, Entretenimiento).
     */
    private String categoria;

    /**
     * Cantidad total de cuotas pactadas para la transacción.
     */
    @Column(nullable = false)
    @NotNull
    @Builder.Default
    private Integer cuotas = 1;

    /**
     * Lista de cuotas individuales generadas para esta transacción.
     * La relación es gestionada en cascada (CascadeType.ALL).
     */
    @OneToMany(mappedBy = "transaccion", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Cuota> cuotasAsociadas;

    /**
     * Monto total de la transacción antes de dividir en cuotas.
     */
    @Column(nullable = false)
    @NotNull
    private Double montoTotal;

    /**
     * Valor de cada cuota individual.
     */
    @Column(nullable = false)
    @NotNull
    private Double montoCuota;

    /**
     * Fecha y hora técnica de registro en el sistema.
     */
    @CreationTimestamp
    private LocalDateTime creadoEn;

    /**
     * Tarjeta utilizada para realizar la transacción.
     * Relación obligatoria cargada de forma diferida.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tarjeta_id", nullable = false)
    @JsonIgnore
    private Tarjeta tarjeta;

}
