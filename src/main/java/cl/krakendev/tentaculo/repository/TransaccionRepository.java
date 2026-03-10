package cl.krakendev.tentaculo.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.krakendev.tentaculo.model.Tarjeta;
import cl.krakendev.tentaculo.model.Transaccion;

/**
 * Repositorio para la gestión de transacciones históricas.
 */
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    @Query("SELECT DISTINCT t FROM Transaccion t JOIN t.cuotasAsociadas c WHERE t.tarjeta = :tarjeta AND c.mes = :mes AND c.anio = :anio")
    List<Transaccion> findByTarjetaAndCuotaMesAndAnio(@Param("tarjeta") Tarjeta tarjeta, @Param("mes") Integer mes, @Param("anio") Integer anio);

}
