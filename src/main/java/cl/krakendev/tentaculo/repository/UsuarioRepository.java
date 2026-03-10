package cl.krakendev.tentaculo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.krakendev.tentaculo.model.Usuario;

/**
 * Repositorio para la gestión de persistencia de la entidad Usuario.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca un usuario por su dirección de correo electrónico.
     * 
     * @param email Correo electrónico a buscar.
     * @return Un Optional que contiene el Usuario si se encuentra, o vacío si no.
     */
    Optional<Usuario> findByEmail(String email);

}
