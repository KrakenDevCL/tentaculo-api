package cl.krakendev.tentaculo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.krakendev.tentaculo.model.Servicio;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.model.Servicio.EstadoServicio;

/**
 * Repositorio para la gestión de servicios mensuales asociados a usuarios.
 */
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    /**
     * Busca los servicios de un usuario para un periodo específico.
     * 
     * @param usuario Propietario de los servicios.
     * @param mes     Mes del periodo (1-12).
     * @param anio    Año del periodo.
     * @return Lista de servicios encontrados.
     */
    List<Servicio> findByUsuarioAndMesAndAnio(Usuario usuario, Integer mes, Integer anio);

    /**
     * Busca servicios de un usuario filtrados por su estado actual.
     * 
     * @param usuario Propietario de los servicios.
     * @param estado  Estado del servicio (ej: ACTIVO, INACTIVO).
     * @return Lista de servicios en el estado especificado.
     */
    List<Servicio> findByUsuarioAndEstado(Usuario usuario, EstadoServicio estado);

    /**
     * Busca servicios de un usuario dentro de una categoría específica.
     * 
     * @param usuario   Propietario de los servicios.
     * @param categoria Nombre de la categoría.
     * @return Lista de servicios de la categoría.
     */
    List<Servicio> findByUsuarioAndCategoria(Usuario usuario, String categoria);

}
