package cl.krakendev.tentaculo.service;

import cl.krakendev.tentaculo.dto.request.LoginRequest;
import cl.krakendev.tentaculo.dto.request.RegisterRequest;
import cl.krakendev.tentaculo.dto.response.JwtResponse;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.repository.UsuarioRepository;
import cl.krakendev.tentaculo.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servicio encargado de la lógica de negocio para la autenticación del sistema.
 * Gestiona el registro de nuevos usuarios con encriptación de contraseñas
 * y el proceso de inicio de sesión con generación de tokens JWT.
 */
@Service
public class AuthService {

    /**
     * Repositorio para la gestión de persistencia de usuarios.
     */
    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Utilidad para el hashing de contraseñas (BCrypt).
     */
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    /**
     * Utilidad para la generación y gestión de tokens JWT.
     */
    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Registra un nuevo usuario en el sistema.
     * Verifica que el email no esté en uso, encripta la contraseña y guarda el
     * usuario.
     *
     * @param request Datos del registro (nombre, email, password).
     * @return El objeto Usuario persistido en la base de datos.
     * @throws RuntimeException Si el usuario ya existe con ese email.
     */
    public Usuario register(RegisterRequest request) {
        usuarioRepository.findByEmail(request.getEmail()).ifPresent(u -> {
            throw new RuntimeException("Usuario ya existe");
        });

        String passwordEncriptada = passwordEncoder.encode(request.getPassword());

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncriptada)
                .build();

        return usuarioRepository.save(usuario);
    }

    /**
     * Autentica a un usuario y genera un token JWT si las credenciales son válidas.
     *
     * @param request Datos del login (email, password).
     * @return Objeto JwtResponse con el token generado e información básica del
     *         usuario.
     * @throws RuntimeException Si el usuario no es encontrado o la contraseña es
     *                          incorrecta.
     */
    public JwtResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        String token = jwtUtil.generateToken(usuario.getEmail());

        return new JwtResponse(token, usuario.getId(), usuario.getEmail(), usuario.getNombre(),
                usuario.getPresupuestoMensual(), usuario.getSaldoEstimado());
    }
}