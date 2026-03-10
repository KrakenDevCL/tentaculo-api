package cl.krakendev.tentaculo.controller;

import cl.krakendev.tentaculo.dto.request.ServicioRequest;
import cl.krakendev.tentaculo.model.Servicio;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.service.ServicioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de servicios (gastos mensuales).
 * <p>
 * Expone endpoints para crear, listar, modificar y eliminar servicios asociados
 * al usuario autenticado.
 * </p>
 */
@RestController
@RequestMapping("/api/servicios")
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    /**
     * Crea un nuevo servicio para el usuario autenticado.
     * <p>
     * Endpoint: POST /api/servicios
     * </p>
     *
     * @param request Objeto {@link ServicioRequest} con los datos del nuevo
     *                servicio. Validado automáticamente.
     * @param usuario Usuario autenticado inyectado por Spring Security.
     * @return {@link ResponseEntity} con el servicio creado y estado HTTP 201
     *         (Created).
     */
    @PostMapping
    public ResponseEntity<Servicio> crearServicio(
            @Valid @RequestBody ServicioRequest request,
            @AuthenticationPrincipal Usuario usuario // ¡El filtro JWT nos inyecta el usuario aquí!
    ) {
        Servicio nuevoServicio = servicioService.crearServicio(request, usuario);
        return ResponseEntity.status(201).body(nuevoServicio);
    }

    /**
     * Lista los servicios del usuario para un mes y año específicos.
     * <p>
     * Endpoint: GET /api/servicios?mes={mes}&anio={anio}
     * </p>
     *
     * @param mes     Mes a consultar (1-12).
     * @param anio    Año a consultar.
     * @param usuario Usuario autenticado inyectado por Spring Security.
     * @return {@link ResponseEntity} con la lista de servicios filtrada.
     */
    @GetMapping
    public ResponseEntity<List<Servicio>> listarServicios(
            @RequestParam Integer mes,
            @RequestParam Integer anio,
            @AuthenticationPrincipal Usuario usuario) {
        List<Servicio> servicios = servicioService.listarServicios(usuario, mes, anio);
        return ResponseEntity.ok(servicios);
    }

    /**
     * Alterna el estado de pago de un servicio.
     * <p>
     * Endpoint: PATCH /api/servicios/{id}/pagar
     * Cambia el estado de PENDIENTE a PAGADO y viceversa.
     * </p>
     *
     * @param id      ID del servicio a modificar.
     * @param usuario Usuario autenticado inyectado por Spring Security.
     * @return {@link ResponseEntity} con el servicio actualizado.
     */
    @PatchMapping("/{id}/pagar")
    public ResponseEntity<Servicio> alternarEstado(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario) {
        Servicio servicioActualizado = servicioService.alternarEstadoPago(id, usuario);
        return ResponseEntity.ok(servicioActualizado);
    }

    /**
     * Elimina un servicio existente.
     * <p>
     * Endpoint: DELETE /api/servicios/{id}
     * </p>
     *
     * @param id      ID del servicio a eliminar.
     * @param usuario Usuario autenticado inyectado por Spring Security.
     * @return {@link ResponseEntity} con un mensaje de confirmación.
     */
    /**
     * Actualiza un servicio existente.
     * <p>
     * Endpoint: PUT /api/servicios/{id}
     * </p>
     *
     * @param id      ID del servicio a editar.
     * @param request Datos actualizados del servicio.
     * @param usuario Usuario autenticado.
     * @return {@link ResponseEntity} con el servicio actualizado.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Servicio> editarServicio(
            @PathVariable Long id,
            @Valid @RequestBody ServicioRequest request,
            @AuthenticationPrincipal Usuario usuario) {
        Servicio servicioActualizado = servicioService.editarServicio(id, request, usuario);
        return ResponseEntity.ok(servicioActualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarServicio(
            @PathVariable Long id,
            @AuthenticationPrincipal Usuario usuario) {
        servicioService.eliminarServicio(id, usuario);
        return ResponseEntity.ok().body("Servicio eliminado correctamente");
    }
}