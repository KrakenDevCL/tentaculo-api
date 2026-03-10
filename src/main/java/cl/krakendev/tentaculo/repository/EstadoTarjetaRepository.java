package cl.krakendev.tentaculo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.krakendev.tentaculo.model.EstadoTarjeta;
import cl.krakendev.tentaculo.model.Tarjeta;

public interface EstadoTarjetaRepository extends JpaRepository<EstadoTarjeta, Long> {

    Optional<EstadoTarjeta> findByTarjetaAndMesAndAnio(Tarjeta tarjeta, Integer mes, Integer anio);

}
