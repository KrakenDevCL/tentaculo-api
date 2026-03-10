package cl.krakendev.tentaculo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import cl.krakendev.tentaculo.dto.request.LoginRequest;
import cl.krakendev.tentaculo.dto.request.RegisterRequest;
import cl.krakendev.tentaculo.dto.response.JwtResponse;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.service.AuthService;

import jakarta.validation.Valid;

/**
 * Controlador REST para gestionar las operaciones de autenticación.
 * Proporciona endpoints para el registro de nuevos usuarios y el inicio de
 * sesión.
 * Todos los endpoints bajo este controlador son públicos por configuración de
 * seguridad.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * Servicio de autenticación que contiene la lógica de negocio.
     */
    @Autowired
    private AuthService authService;

    /**
     * Endpoint para registrar un nuevo usuario en el sistema.
     *
     * @param request Datos del registro (nombre, email, password) validados.
     * @return ResponseEntity con el usuario creado y código de estado 201
     *         (Created).
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        Usuario usuario = authService.register(request);
        return ResponseEntity.status(201).body(usuario); // 201 CREATED
    }

    /**
     * Endpoint para autenticar un usuario y obtener un token JWT.
     *
     * @param request Credenciales de acceso (email, password) validadas.
     * @return ResponseEntity con el token JWT e información del usuario, código 200
     *         (OK).
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse response = authService.login(request);
        return ResponseEntity.ok(response); // 200 OK
    }
}
