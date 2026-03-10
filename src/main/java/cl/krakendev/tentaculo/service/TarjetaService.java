package cl.krakendev.tentaculo.service;

import cl.krakendev.tentaculo.dto.request.TarjetaRequest;
import cl.krakendev.tentaculo.model.Tarjeta;
import cl.krakendev.tentaculo.model.Tarjeta.TipoTarjeta;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.repository.TarjetaRepository;
import cl.krakendev.tentaculo.repository.EstadoTarjetaRepository;
import cl.krakendev.tentaculo.model.EstadoTarjeta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio encargado de gestionar la lógica de negocio relacionada con las
 * tarjetas.
 * Proporciona métodos para crear, listar y eliminar tarjetas asociadas a un
 * usuario.
 */
@Service
public class TarjetaService {

    /**
     * Repositorio para operaciones de persistencia de tarjetas.
     */
    @Autowired
    private TarjetaRepository tarjetaRepository;

    /**
     * Crea una nueva tarjeta para un usuario específico a partir de un objeto de
     * solicitud.
     * Realiza la conversión de tipos (ej. String a Enum) y construye la entidad
     * persistente.
     *
     * @param request Objeto {@link TarjetaRequest} con los datos necesarios para
     *                crear la tarjeta.
     * @param usuario El {@link Usuario} propietario de la tarjeta.
     * @return La entidad {@link Tarjeta} creada y persistida en la base de datos.
     * @throws IllegalArgumentException si el tipo de tarjeta proporcionado no es
     *                                  válido.
     */
    public Tarjeta crearTarjeta(TarjetaRequest request, Usuario usuario) {
        // Construcción de la entidad Tarjeta a partir del DTO de solicitud
        Tarjeta nuevaTarjeta = Tarjeta.builder()
                .banco(request.getBanco())
                .nombre(request.getNombre())
                // Normalización y conversión del tipo de tarjeta a Enum
                .tipo(TipoTarjeta.valueOf(request.getTipo().toUpperCase()))
                .limite(request.getLimite())
                .diaCierre(request.getDiaCierre())
                .diaPago(request.getDiaPago())
                .colorInicio(request.getColorInicio())
                .colorFin(request.getColorFin())
                .icono(request.getIcono())
                .ultimosDigitos(request.getUltimosDigitos())
                .fechaVencimiento(request.getFechaVencimiento())
                .usuario(usuario)
                .build();

        return tarjetaRepository.save(nuevaTarjeta);
    }

    /**
     * Recupera todas las tarjetas asociadas a un usuario en particular.
     *
     * @param usuario El {@link Usuario} del cual se desean listar las tarjetas.
     * @return Una lista de objetos {@link Tarjeta} pertenecientes al usuario.
     */
    public List<Tarjeta> listarTarjetas(Usuario usuario) {
        return tarjetaRepository.findByUsuario(usuario);
    }

    /**
     * Actualiza los datos de una tarjeta existente.
     * Verifica que la tarjeta exista y que pertenezca al usuario que solicita la
     * actualización.
     *
     * @param id      Identificador único de la tarjeta a actualizar.
     * @param request Objeto {@link TarjetaRequest} con los datos actualizados.
     * @param usuario El {@link Usuario} que solicita la actualización.
     * @return La entidad {@link Tarjeta} actualizada.
     * @throws RuntimeException si la tarjeta no existe o si el usuario no es el
     *                          propietario.
     */
    public Tarjeta actualizarTarjeta(Long id, TarjetaRequest request, Usuario usuario) {
        Tarjeta tarjeta = tarjetaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        if (!tarjeta.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para actualizar esta tarjeta");
        }

        tarjeta.setBanco(request.getBanco());
        tarjeta.setNombre(request.getNombre());
        tarjeta.setTipo(TipoTarjeta.valueOf(request.getTipo().toUpperCase()));
        tarjeta.setLimite(request.getLimite());
        tarjeta.setDiaCierre(request.getDiaCierre());
        tarjeta.setDiaPago(request.getDiaPago());
        tarjeta.setColorInicio(request.getColorInicio());
        tarjeta.setColorFin(request.getColorFin());
        tarjeta.setIcono(request.getIcono());
        tarjeta.setUltimosDigitos(request.getUltimosDigitos());
        tarjeta.setFechaVencimiento(request.getFechaVencimiento());

        return tarjetaRepository.save(tarjeta);
    }

    /**
     * Elimina una tarjeta específica del sistema, previa validación de propiedad.
     * Verifica que la tarjeta exista y que pertenezca al usuario que solicita la
     * eliminación.
     *
     * @param id      Identificador único de la tarjeta a eliminar.
     * @param usuario El {@link Usuario} que solicita la eliminación.
     * @throws RuntimeException si la tarjeta no existe o si el usuario no es el
     *                          propietario.
     */
    public void eliminarTarjeta(Long id, Usuario usuario) {
        Tarjeta tarjeta = tarjetaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        // Validación de seguridad para asegurar la propiedad del recurso
        if (!tarjeta.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para eliminar esta tarjeta");
        }

        tarjetaRepository.deleteById(id);
    }

    @Autowired
    private EstadoTarjetaRepository estadoTarjetaRepository;

    /**
     * Alterna el estado (PENDIENTE <-> PAGADO) del ciclo de la tarjeta.
     */
    public boolean alternarEstadoMensual(Long id, Integer mes, Integer anio, Usuario usuario) {
        Tarjeta tarjeta = tarjetaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        if (!tarjeta.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso");
        }

        EstadoTarjeta estado = estadoTarjetaRepository.findByTarjetaAndMesAndAnio(tarjeta, mes, anio)
                .orElseGet(() -> {
                    EstadoTarjeta nuevo = new EstadoTarjeta();
                    nuevo.setTarjeta(tarjeta);
                    nuevo.setMes(mes);
                    nuevo.setAnio(anio);
                    nuevo.setEstado(EstadoTarjeta.EstadoPago.PENDIENTE);
                    return nuevo;
                });

        if (estado.getEstado() == EstadoTarjeta.EstadoPago.PENDIENTE) {
            estado.setEstado(EstadoTarjeta.EstadoPago.PAGADO);
        } else {
            estado.setEstado(EstadoTarjeta.EstadoPago.PENDIENTE);
        }

        estadoTarjetaRepository.save(estado);
        return estado.getEstado() == EstadoTarjeta.EstadoPago.PAGADO;
    }

    /**
     * Retorna "true" si el ciclo indicado esta pagado, false si es pendiente o no
     * existe registro.
     */
    public boolean obtenerEstadoMensual(Long id, Integer mes, Integer anio) {
        Tarjeta tarjeta = tarjetaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        return estadoTarjetaRepository.findByTarjetaAndMesAndAnio(tarjeta, mes, anio)
                .map(e -> e.getEstado() == EstadoTarjeta.EstadoPago.PAGADO)
                .orElse(false);
    }
}