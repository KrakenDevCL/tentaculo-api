package cl.krakendev.tentaculo.controller;

import cl.krakendev.tentaculo.dto.request.TarjetaRequest;
import cl.krakendev.tentaculo.model.Tarjeta;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.service.TarjetaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de tarjetas bancarias.
 * Expone endpoints para crear, listar y eliminar tarjetas asociadas al usuario
 * autenticado.
 * <p>
 * Ruta base: /api/tarjetas
 * </p>
 */
@RestController
@RequestMapping("/api/tarjetas")
public class TarjetaController {

    @Autowired
    private TarjetaService tarjetaService;

    /**
     * Crea una nueva tarjeta vinculada al usuario autenticado.
     * Recibe los datos de la tarjeta en el cuerpo de la petición y los valida antes
     * de procesarlos.
     *
     * @param request Objeto {@link TarjetaRequest} con la información de la nueva
     *                tarjeta (banco, tipo, límites, etc.).
     * @param usuario El usuario autenticado que realiza la petición (inyectado
     *                automáticamente por Spring Security).
     * @return {@link ResponseEntity} con el objeto {@link Tarjeta} creado y código
     *         de estado HTTP 201 (Created).
     */
    @PostMapping
    public ResponseEntity<Tarjeta> crearTarjeta(
            @Valid @RequestBody TarjetaRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        Tarjeta nuevaTarjeta = tarjetaService.crearTarjeta(request, usuario);
        return ResponseEntity.status(201).body(nuevaTarjeta);
    }

    /**
     * Obtiene la lista completa de tarjetas pertenecientes al usuario autenticado.
     *
     * @param usuario El usuario autenticado que realiza la consulta.
     * @return {@link ResponseEntity} con una lista de objetos {@link Tarjeta} y
     *         código de estado HTTP 200 (OK).
     */
    @GetMapping
    public ResponseEntity<List<Tarjeta>> listarTarjetas(
            @AuthenticationPrincipal Usuario usuario) {
        List<Tarjeta> tarjetas = tarjetaService.listarTarjetas(usuario);
        return ResponseEntity.ok(tarjetas);
    }

    /**
     * Actualiza una tarjeta específica del sistema.
     * Se valida internamente que la tarjeta pertenezca al usuario autenticado antes
     * de proceder con la actualización.
     *
     * @param id      Identificador único (ID) de la tarjeta a actualizar.
     * @param request Objeto {@link TarjetaRequest} con los nuevos datos.
     * @param usuario El usuario autenticado que solicita la actualización.
     * @return {@link ResponseEntity} con el objeto {@link Tarjeta} actualizado y
     *         código
     *         de estado HTTP 200 (OK).
     */
    @PutMapping("/{id}")
    public ResponseEntity<Tarjeta> actualizarTarjeta(
            @PathVariable Long id,
            @Valid @RequestBody TarjetaRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        Tarjeta tarjetaActualizada = tarjetaService.actualizarTarjeta(id, request, usuario);
        return ResponseEntity.ok(tarjetaActualizada);
    }

    /**
     * Elimina una tarjeta específica del sistema.
     * Se valida internamente que la tarjeta pertenezca al usuario autenticado antes
     * de proceder con la eliminación.
     *
     * @param id      Identificador único (ID) de la tarjeta a eliminar.
     * @param usuario El usuario autenticado que solicita la eliminación.
     * @return {@link ResponseEntity} con un mensaje de confirmación y código de
     *         estado HTTP 200 (OK).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarTarjeta(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario) {
        tarjetaService.eliminarTarjeta(id, usuario);
        return ResponseEntity.ok().body("Tarjeta eliminada correctamente");
    }

    /**
     * Alterna el estado (PENDIENTE <-> PAGADO) del ciclo de la tarjeta para un mes
     * y año dados.
     */
    @PostMapping("/{id}/estado")
    public ResponseEntity<Boolean> alternarEstadoMensual(
            @PathVariable Long id,
            @RequestParam Integer mes,
            @RequestParam Integer anio,
            @AuthenticationPrincipal Usuario usuario) {
        boolean estaPagado = tarjetaService.alternarEstadoMensual(id, mes, anio, usuario);
        return ResponseEntity.ok(estaPagado);
    }

    /**
     * Consulta si el ciclo de la tarjeta para un mes y año dados está pagado.
     */
    @GetMapping("/{id}/estado")
    public ResponseEntity<Boolean> obtenerEstadoMensual(
            @PathVariable Long id,
            @RequestParam Integer mes,
            @RequestParam Integer anio) {
        boolean estaPagado = tarjetaService.obtenerEstadoMensual(id, mes, anio);
        return ResponseEntity.ok(estaPagado);
    }
}
