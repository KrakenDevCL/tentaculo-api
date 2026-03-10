package cl.krakendev.tentaculo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import cl.krakendev.tentaculo.dto.request.UsuarioUpdateRequest;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.repository.UsuarioRepository;

/**
 * Servicio encargado de la gestión de información de los usuarios del sistema.
 * Sigue el Principio de Responsabilidad Única (SRP) dedicándose exclusivamente
 * a las operaciones de perfil y extracción segura del contexto de seguridad.
 */
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    /**
     * Obtiene el usuario actualmente autenticado desde el contexto de seguridad.
     * 
     * @return El objeto Usuario autenticado.
     * @throws RuntimeException Si no hay un usuario autenticado.
     */
    public Usuario getUsuarioAutenticado() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof Usuario) {
            // Recargamos de la DB para asegurar que tenemos la versión más reciente
            return usuarioRepository.findById(((Usuario) principal).getId())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        }
        throw new RuntimeException("No hay usuario autenticado");
    }

    /**
     * Actualiza los datos del perfil del usuario autenticado en la base de datos.
     * Permite modificar el nombre, presupuesto mensual estimado y los ahorros.
     * 
     * @param request Objeto DTO {@link UsuarioUpdateRequest} con los datos a
     *                actualizar.
     * @return El objeto {@link Usuario} con la información recién persistida.
     */
    public Usuario actualizarPerfil(UsuarioUpdateRequest request) {
        Usuario usuario = getUsuarioAutenticado();

        usuario.setNombre(request.getNombre());
        usuario.setPresupuestoMensual(request.getPresupuestoMensual());
        usuario.setSaldoEstimado(request.getSaldoEstimado());

        return usuarioRepository.save(usuario);
    }
}
