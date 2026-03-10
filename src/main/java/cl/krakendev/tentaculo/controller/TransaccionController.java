package cl.krakendev.tentaculo.controller;

import cl.krakendev.tentaculo.dto.request.TransaccionRequest;
import cl.krakendev.tentaculo.dto.response.TransaccionDetalleResponse;
import cl.krakendev.tentaculo.model.Transaccion;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.service.TransaccionService;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión de transacciones asociadas a tarjetas.
 * Proporciona endpoints para el registro de compras y operaciones financieras.
 */
@RestController
@RequestMapping("/api/tarjetas")
public class TransaccionController {

    /**
     * Servicio para la lógica de negocio de transacciones.
     */
    @Autowired
    private TransaccionService transaccionService;

    /**
     * Obtiene el listado de transacciones asociadas a una tarjeta filtradas por mes
     * y año.
     *
     * @param tarjetaId ID de la tarjeta a consultar.
     * @param mes       Mes de consulta (parámetro de consulta).
     * @param anio      Año de consulta (parámetro de consulta).
     * @param usuario   Usuario autenticado obtenido del contexto de seguridad.
     * @return ResponseEntity con la lista de transacciones y estado HTTP 200 (OK).
     */
    @GetMapping("/{tarjetaId}/transacciones")
    public ResponseEntity<List<TransaccionDetalleResponse>> listarTransacciones(
            @PathVariable Long tarjetaId,
            @RequestParam Integer mes,
            @RequestParam Integer anio,
            @AuthenticationPrincipal Usuario usuario) {

        List<TransaccionDetalleResponse> transacciones = transaccionService.listarTransacciones(tarjetaId, mes, anio,
                usuario);
        return ResponseEntity.ok(transacciones);
    }

    /**
     * Alterna el estado de pago de una cuota específica para una transacción en un
     * periodo determinado.
     *
     * @param tarjetaId ID de la tarjeta.
     * @param id        ID de la transacción.
     * @param mes       Mes del periodo.
     * @param anio      Año del periodo.
     * @param usuario   Usuario autenticado.
     * @return ResponseEntity con el nuevo estado de pago (true/false).
     */
    @PostMapping("/{tarjetaId}/transacciones/{id}/pago")
    public ResponseEntity<Boolean> alternarPagoCuota(
            @PathVariable Long tarjetaId,
            @PathVariable Long id,
            @RequestParam Integer mes,
            @RequestParam Integer anio,
            @AuthenticationPrincipal Usuario usuario) {

        boolean pagada = transaccionService.alternarPagoCuota(tarjetaId, id, mes, anio, usuario);
        return ResponseEntity.ok(pagada);
    }

    /**
     * Registra una nueva transacción de compra para una tarjeta específica.
     * Genera automáticamente el calendario de cuotas basado en la solicitud.
     *
     * @param tarjetaId ID de la tarjeta asociada a la transacción.
     * @param request   DTO con los detalles de la compra (monto, cuotas,
     *                  descripción, etc.).
     * @param usuario   Usuario autenticado obtenido del contexto de seguridad.
     * @return ResponseEntity con la transacción creada y estado HTTP 201 (Created).
     */
    @PostMapping("/{tarjetaId}/transacciones")
    public ResponseEntity<Transaccion> crearTransaccion(
            @PathVariable Long tarjetaId,
            @Valid @RequestBody TransaccionRequest request,
            @AuthenticationPrincipal Usuario usuario) {

        Transaccion nuevaTransaccion = transaccionService.registrarCompra(tarjetaId, request, usuario);
        return ResponseEntity.status(201).body(nuevaTransaccion);
    }

    /**
     * Elimina una transacción específica y su calendario de cuotas asociado.
     * Verifica la autorización del usuario antes de proceder con la eliminación.
     *
     * @param tarjetaId ID de la tarjeta asociada (requerido por convención REST).
     * @param id        ID de la transacción a eliminar.
     * @param usuario   Usuario autenticado.
     * @return ResponseEntity con mensaje de éxito o error.
     */
    @DeleteMapping("/{tarjetaId}/transacciones/{id}")
    public ResponseEntity<?> eliminarTransaccion(
            @PathVariable Long tarjetaId,
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario) {

        transaccionService.eliminarTransaccion(id, usuario);

        return ResponseEntity.ok().body("Transacción y sus cuotas eliminadas con éxito 🐙");
    }
}