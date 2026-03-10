package cl.krakendev.tentaculo.service;

import cl.krakendev.tentaculo.dto.request.ServicioRequest;
import cl.krakendev.tentaculo.model.Servicio;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.model.Servicio.EstadoServicio;
import cl.krakendev.tentaculo.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de la lógica de negocio relacionada con la gestión de
 * Servicios (gastos mensuales).
 * <p>
 * Proporciona funcionalidades para crear, listar, modificar el estado de pago y
 * eliminar servicios
 * asociados a un usuario específico.
 * </p>
 */
@Service
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    /**
     * Crea un nuevo registro de servicio para un usuario.
     * <p>
     * Convierte el DTO de solicitud en una entidad {@link Servicio}, asignando el
     * usuario propietario
     * y estableciendo el estado inicial como PENDIENTE.
     * </p>
     *
     * @param request Objeto con los datos del servicio a crear (nombre, categoría,
     *                monto, fecha, etc.).
     * @param usuario Usuario autenticado que será el propietario del servicio.
     * @return La entidad {@link Servicio} persistida en la base de datos.
     */
    public Servicio crearServicio(ServicioRequest request, Usuario usuario) {
        Servicio nuevoServicio = Servicio.builder()
                .nombre(request.getNombre())
                .categoria(request.getCategoria())
                .monto(request.getMonto().doubleValue())
                .diaVencimiento(request.getDiaVencimiento())
                .mes(request.getMes())
                .anio(request.getAnio())
                .estado(EstadoServicio.PENDIENTE) // Por defecto
                .usuario(usuario)
                .build();

        return servicioRepository.save(nuevoServicio);
    }

    /**
     * Recupera una lista de servicios asociados a un usuario para un periodo (mes y
     * año) específico.
     *
     * @param usuario Usuario propietario de los servicios.
     * @param mes     Número del mes a consultar (1-12).
     * @param anio    Año a consultar.
     * @return Lista de entidades {@link Servicio} que coinciden con los criterios.
     */
    public List<Servicio> listarServicios(Usuario usuario, Integer mes, Integer anio) {
        return servicioRepository.findByUsuarioAndMesAndAnio(usuario, mes, anio);
    }

    /**
     * Alterna el estado de pago de un servicio entre PAGADO y PENDIENTE.
     * <p>
     * Verifica que el servicio exista y que pertenezca al usuario proporcionado
     * antes de realizar el cambio.
     * </p>
     *
     * @param id      Identificador único del servicio a modificar.
     * @param usuario Usuario que solicita la modificación (para validación de
     *                seguridad).
     * @return La entidad {@link Servicio} con el estado actualizado.
     * @throws RuntimeException Si el servicio no existe o no pertenece al usuario.
     */
    public Servicio alternarEstadoPago(Long id, Usuario usuario) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

        if (!servicio.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para modificar este servicio");
        }

        if (servicio.getEstado() == EstadoServicio.PENDIENTE) {
            servicio.setEstado(EstadoServicio.PAGADO);
        } else {
            servicio.setEstado(EstadoServicio.PENDIENTE);
        }

        return servicioRepository.save(servicio);
    }

    /**
     * Elimina un registro de servicio del sistema.
     * <p>
     * Realiza una validación de propiedad para asegurar que solo el dueño del
     * servicio pueda eliminarlo.
     * </p>
     *
     * @param id      Identificador único del servicio a eliminar.
     * @param usuario Usuario que solicita la eliminación.
     * @throws RuntimeException Si el servicio no existe o no pertenece al usuario.
     */
    /**
     * Actualiza un servicio existente.
     *
     * @param id      ID del servicio a editar.
     * @param request Datos actualizados.
     * @param usuario Usuario propietario del servicio.
     * @return El servicio actualizado.
     */
    public Servicio editarServicio(Long id, ServicioRequest request, Usuario usuario) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

        if (!servicio.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para editar este servicio");
        }

        servicio.setNombre(request.getNombre());
        servicio.setCategoria(request.getCategoria());
        servicio.setMonto(request.getMonto().doubleValue());
        servicio.setDiaVencimiento(request.getDiaVencimiento());

        return servicioRepository.save(servicio);
    }

    public void eliminarServicio(Long id, Usuario usuario) {
        Servicio servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado"));

        if (!servicio.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para eliminar este servicio");
        }

        servicioRepository.deleteById(id);
    }
}
