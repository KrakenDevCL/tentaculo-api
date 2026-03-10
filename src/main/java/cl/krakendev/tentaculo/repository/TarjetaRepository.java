package cl.krakendev.tentaculo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.krakendev.tentaculo.model.Tarjeta;
import cl.krakendev.tentaculo.model.Usuario;

/**
 * Repositorio para la gestión de tarjetas bancarias.
 */
public interface TarjetaRepository extends JpaRepository<Tarjeta, Long> {

    /**
     * Obtiene todas las tarjetas asociadas a un usuario específico.
     * 
     * @param usuario Dueño de las tarjetas.
     * @return Lista de tarjetas vinculadas al usuario.
     */
    List<Tarjeta> findByUsuario(Usuario usuario);

}
