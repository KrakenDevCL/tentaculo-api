package cl.krakendev.tentaculo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.krakendev.tentaculo.model.Cuota;
import cl.krakendev.tentaculo.model.Usuario;

/**
 * Repositorio para la gestión de cuotas y cálculos de deuda por periodo.
 */
public interface CuotaRepository extends JpaRepository<Cuota, Long> {

    /**
     * Busca todas las cuotas asociadas a un usuario para un mes y año específicos.
     * Utiliza navegación de propiedades (Transaccion -> Tarjeta -> Usuario).
     * 
     * @param usuario Propietario de la tarjeta con la que se compró.
     * @param mes     Mes del periodo de pago.
     * @param anio    Año del periodo de pago.
     * @return Lista de cuotas del periodo.
     */
    List<Cuota> findByTransaccionTarjetaUsuarioAndMesAndAnio(Usuario usuario, Integer mes, Integer anio);

    /**
     * Calcula la sumatoria total de montos de cuotas para un usuario en un periodo.
     * Especialmente útil para resúmenes de facturación mensual.
     * 
     * @param usuario El usuario para el cual sumar los montos.
     * @param mes     Mes de interés.
     * @param anio    Año de interés.
     * @return Suma total en formato Long (centavos/moneda base).
     */
    @Query("SELECT SUM(c.monto) FROM Cuota c WHERE c.transaccion.tarjeta.usuario = :usuario AND c.mes = :mes AND c.anio = :anio")
    Double sumMontoByUsuarioAndMesAndAnio(
            @Param("usuario") Usuario usuario,
            @Param("mes") Integer mes,
            @Param("anio") Integer anio);

}
