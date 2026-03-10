package cl.krakendev.tentaculo.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO que representa una solicitud de registro de nuevo usuario.
 * Contiene la información necesaria y las reglas de validación básica.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    /**
     * Dirección de correo electrónico única para el nuevo usuario.
     */
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    private String email;

    /**
     * Contraseña elegida por el usuario (será cifrada antes de persistir).
     */
    @NotBlank(message = "La contraseña es obligatoria")
    private String password;

    /**
     * Nombre completo o alias del usuario.
     */
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
}
