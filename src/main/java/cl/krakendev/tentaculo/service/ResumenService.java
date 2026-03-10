package cl.krakendev.tentaculo.service;

import cl.krakendev.tentaculo.dto.response.MesHistoricoDTO;
import cl.krakendev.tentaculo.dto.response.ResumenMensualDTO;
import cl.krakendev.tentaculo.model.Servicio;
import cl.krakendev.tentaculo.model.Servicio.EstadoServicio;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.repository.CuotaRepository;
import cl.krakendev.tentaculo.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Servicio encargado de generar consolidados financieros mensuales.
 * Centraliza el cálculo de proyecciones de gasto combinando servicios básicos
 * y calendarios de pago de tarjetas de crédito.
 */
@Service
public class ResumenService {

    /**
     * Repositorio para la gestión de servicios básicos.
     */
    @Autowired
    private ServicioRepository servicioRepository;

    /**
     * Repositorio para la gestión y consulta de cuotas de tarjetas.
     */
    @Autowired
    private CuotaRepository cuotaRepository;

    /**
     * Calcula y retorna el resumen financiero detallado para un usuario en un
     * período mensual.
     *
     * @param mes     Mes de consulta de los indicadores.
     * @param anio    Año de consulta de los indicadores.
     * @param usuario Usuario propietario de los datos financieros.
     * @return DTO con los totales consolidados y estadísticas de pago.
     */
    public ResumenMensualDTO obtenerResumenDelMes(Integer mes, Integer anio, Usuario usuario) {

        // Recuperación de servicios asociados al usuario para el período especificado
        List<Servicio> serviciosDelMes = servicioRepository.findByUsuarioAndMesAndAnio(usuario, mes, anio);

        double totalServicios = 0.0;
        int pendientes = 0;

        // Procesamiento de servicios para totalizar montos y contabilizar estados
        // pendientes
        for (Servicio s : serviciosDelMes) {
            totalServicios += s.getMonto();
            if (s.getEstado() == EstadoServicio.PENDIENTE) {
                pendientes++;
            }
        }

        // Recuperación de la sumatoria de cuotas de tarjetas para el período mediante
        // JPQL personalizado
        Double totalTarjetas = cuotaRepository.sumMontoByUsuarioAndMesAndAnio(usuario, mes, anio);

        // Normalización de valores nulos a cero para consistencia en el cálculo
        if (totalTarjetas == null) {
            totalTarjetas = 0.0;
        }

        // Cálculo del balance general mensual (Solo tarjetas, servicios son
        // informativos)
        double totalMes = totalTarjetas;

        // Construcción y retorno del objeto de respuesta consolidado
        return ResumenMensualDTO.builder()
                .totalMes(totalMes)
                .totalServicios(totalServicios)
                .totalTarjetas(totalTarjetas)
                .serviciosPendientes(pendientes)
                .build();
    }

    /**
     * Calcula los totales históricos de los últimos 5 meses.
     * Genera una lista cronológica comparando el gasto en servicios y tarjetas
     * para alimentar los gráficos de tendencias del dashboard.
     *
     * @param usuario Usuario propietario de los datos financieros.
     * @return Lista de objetos {@link MesHistoricoDTO} con los últimos 5 períodos.
     */
    public List<MesHistoricoDTO> obtenerHistorico(Usuario usuario) {
        List<MesHistoricoDTO> historico = new ArrayList<>();
        YearMonth mesActual = YearMonth.now();

        // Iteración cronológica de los últimos 5 meses (desde hace 4 meses hasta el
        // actual)
        for (int i = 4; i >= 0; i--) {
            YearMonth mesEvaluado = mesActual.minusMonths(i);
            int m = mesEvaluado.getMonthValue();
            int y = mesEvaluado.getYear();

            // Obtención y capitalización del nombre corto del mes en español
            String nombreMes = mesEvaluado.getMonth().getDisplayName(TextStyle.SHORT, new Locale("es", "ES"));
            nombreMes = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1);

            // Consolidación de montos de servicios básicos
            List<Servicio> serviciosMes = servicioRepository.findByUsuarioAndMesAndAnio(usuario, m, y);
            double totalServicios = serviciosMes.stream().mapToDouble(Servicio::getMonto).sum();

            // Consolidación de montos de cuotas de tarjetas
            Double totalTarjetas = cuotaRepository.sumMontoByUsuarioAndMesAndAnio(usuario, m, y);
            if (totalTarjetas == null) {
                totalTarjetas = 0.0;
            }

            // Construcción del DTO histórico para el período evaluado
            historico.add(MesHistoricoDTO.builder()
                    .mes(nombreMes)
                    .tentaculos(totalServicios)
                    .tarjetas(totalTarjetas)
                    .total(totalTarjetas) // Solo tarjetas influyen en el total
                    .build());
        }

        return historico;
    }

}
