package cl.krakendev.tentaculo.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad que representa a un usuario en el sistema.
 * Almacena información básica de la cuenta, preferencias de moneda y
 * presupuesto mensual.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "usuarios")
public class Usuario {

    /**
     * Identificador único autoincremental del usuario.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre completo del usuario.
     */
    @Column(nullable = false)
    @NotNull
    private String nombre;

    /**
     * Correo electrónico único del usuario. Se utiliza para la autenticación.
     */
    @Column(unique = true, nullable = false)
    @NotNull
    private String email;

    /**
     * Contraseña del usuario.
     * IMPORTANTE: Debe almacenarse siempre de forma cifrada (ej: BCrypt) antes de
     * persistir.
     */
    @Column(nullable = false)
    @NotNull
    private String password;

    /**
     * Código de moneda preferida del usuario (ISO 4217). Valor por defecto: CLP.
     */
    @Builder.Default
    private String moneda = "CLP";

    /**
     * Límite de presupuesto mensual configurado por el usuario.
     */
    private Double presupuestoMensual;

    /**
     * Saldo estimado que el usuario ingresa manualmente.
     * Representa la liquidez real disponible fuera del presupuesto mensual.
     */
    private Double saldoEstimado;

    /**
     * Fecha y hora en que se creó el registro del usuario.
     * Gestionado automáticamente por Hibernate.
     */
    @CreationTimestamp
    private LocalDateTime creadoEn;
}
