package cl.krakendev.tentaculo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.krakendev.tentaculo.dto.request.UsuarioUpdateRequest;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.service.UsuarioService;
import jakarta.validation.Valid;

/**
 * Controlador para la gestión de datos del usuario autenticado.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    /**
     * Actualiza el perfil financiero y de sistema del usuario actualmente
     * autenticado.
     * Valida los campos de entrada antes de proceder con la actualización en la BD.
     * 
     * @param request Objeto {@link UsuarioUpdateRequest} con los datos del perfil a
     *                actualizar (nombre, presupuesto, ahorros).
     * @return Un {@link ResponseEntity} con el objeto {@link Usuario} que contiene
     *         los datos actualizados.
     */
    @PutMapping("/perfil")
    public ResponseEntity<Usuario> actualizarPerfil(@Valid @RequestBody UsuarioUpdateRequest request) {
        Usuario usuarioActualizado = usuarioService.actualizarPerfil(request);
        return ResponseEntity.ok(usuarioActualizado);
    }
}
