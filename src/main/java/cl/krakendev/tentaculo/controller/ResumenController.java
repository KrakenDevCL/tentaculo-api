package cl.krakendev.tentaculo.controller;

import cl.krakendev.tentaculo.dto.response.MesHistoricoDTO;
import cl.krakendev.tentaculo.dto.response.ResumenMensualDTO;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.service.ResumenService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST encargado de proporcionar indicadores financieros para el
 * Dashboard.
 */
@RestController
@RequestMapping("/api/resumen")
public class ResumenController {

    /**
     * Servicio para el cálculo de consolidados financieros.
     */
    @Autowired
    private ResumenService resumenService;

    /**
     * Obtiene el resumen consolidado de gastos (servicios y tarjetas) para un mes y
     * año específicos.
     * Proporciona la data necesaria para las 'stat cards' del dashboard.
     *
     * @param mes     Mes de consulta (parámetro de consulta).
     * @param anio    Año de consulta (parámetro de consulta).
     * @param usuario Usuario autenticado obtenido del contexto de seguridad.
     * @return ResponseEntity con el resumen financiero mensual y estado HTTP 200
     *         (OK).
     */
    @GetMapping
    public ResponseEntity<ResumenMensualDTO> obtenerResumen(
            @RequestParam Integer mes,
            @RequestParam Integer anio,
            @AuthenticationPrincipal Usuario usuario) {

        ResumenMensualDTO resumen = resumenService.obtenerResumenDelMes(mes, anio, usuario);
        return ResponseEntity.ok(resumen);
    }

    /**
     * Obtiene el historial de gastos consolidado de los últimos 5 meses.
     * Utilizado para renderizar gráficos de tendencias en el dashboard.
     *
     * @param usuario Usuario autenticado obtenido del contexto de seguridad.
     * @return ResponseEntity con la lista de datos históricos y estado HTTP 200
     *         (OK).
     */
    @GetMapping("/historico")
    public ResponseEntity<List<MesHistoricoDTO>> obtenerHistorico(
            @AuthenticationPrincipal Usuario usuario) {

        List<MesHistoricoDTO> historico = resumenService.obtenerHistorico(usuario);
        return ResponseEntity.ok(historico);
    }
}
