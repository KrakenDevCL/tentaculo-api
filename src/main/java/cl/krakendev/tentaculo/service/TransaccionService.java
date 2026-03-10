package cl.krakendev.tentaculo.service;

import cl.krakendev.tentaculo.dto.request.TransaccionRequest;
import cl.krakendev.tentaculo.dto.response.TransaccionDetalleResponse;
import cl.krakendev.tentaculo.model.Cuota;
import cl.krakendev.tentaculo.model.EstadoTarjeta;
import cl.krakendev.tentaculo.model.Tarjeta;
import cl.krakendev.tentaculo.model.Transaccion;
import cl.krakendev.tentaculo.model.Usuario;
import cl.krakendev.tentaculo.repository.CuotaRepository;
import cl.krakendev.tentaculo.repository.EstadoTarjetaRepository;
import cl.krakendev.tentaculo.repository.TarjetaRepository;
import cl.krakendev.tentaculo.repository.TransaccionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio encargado de la gestión de transacciones y generación de cuotas.
 * Implementa la lógica de negocio para el registro de compras, validación de
 * propiedad
 * de tarjetas y aplicación del redondeo legal según la normativa chilena.
 * 
 * <p>
 * Este servicio utiliza principios SOLID para asegurar un código mantenible y
 * escalable.
 * </p>
 */
@Service
public class TransaccionService {
    private static final Logger logger = LoggerFactory.getLogger(TransaccionService.class);

    @Autowired
    private TransaccionRepository transaccionRepository;

    @Autowired
    private TarjetaRepository tarjetaRepository;

    @Autowired
    private CuotaRepository cuotaRepository;

    @Autowired
    private EstadoTarjetaRepository estadoTarjetaRepository;

    /**
     * Registra una nueva compra asociada a una tarjeta y genera automáticamente su
     * calendario de cuotas.
     * Utiliza el mesInicio y anioInicio enviados desde el frontend para sincronizar
     * con el ciclo de facturación de la tarjeta.
     *
     * @param tarjetaId Identificador único de la tarjeta de crédito/débito.
     * @param request   Datos de la transacción (monto, cuotas, descripción, etc.).
     * @param usuario   Usuario que realiza la operación para validación de
     *                  propiedad.
     * @return La transacción persistida con sus cuotas asociadas.
     * @throws RuntimeException Si la tarjeta no existe o no pertenece al usuario.
     */
    @Transactional
    public Transaccion registrarCompra(Long tarjetaId, TransaccionRequest request, Usuario usuario) {
        // 1. Validación de existencia y propiedad de la tarjeta
        Tarjeta tarjeta = tarjetaRepository.findById(tarjetaId)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        if (!tarjeta.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para registrar compras en esta tarjeta");
        }

        // 2. Cálculo del monto por cuotas sin redondeos
        double montoTotal = request.getMontoTotal();
        int numCuotas = request.getCuotas() > 0 ? request.getCuotas() : 1;

        double montoCuotaBase = montoTotal / numCuotas;

        // 3. Creación y persistencia de la entidad Transacción
        Transaccion transaccion = Transaccion.builder()
                .descripcion(request.getDescripcion())
                .fecha(request.getFecha())
                .categoria(request.getCategoria())
                .cuotas(numCuotas)
                .montoTotal(montoTotal)
                .montoCuota(montoCuotaBase)
                .tarjeta(tarjeta)
                .build();

        transaccion = transaccionRepository.save(transaccion);

        // 4. Generación automática del calendario de cuotas
        // Se calcula el mes de inicio con base en la fecha de compra y el cierre
        LocalDate periodoInicio = calcularPeriodoInicial(request.getFecha(), tarjeta.getDiaCierre());
        int mesCorriente = periodoInicio.getMonthValue();
        int anioCorriente = periodoInicio.getYear();

        List<Cuota> cuotasAGuardar = new ArrayList<>();

        for (int i = 1; i <= numCuotas; i++) {
            Cuota cuota = Cuota.builder()
                    .numeroCuota(i)
                    .totalCuotas(numCuotas)
                    .monto(montoCuotaBase)
                    .mes(mesCorriente)
                    .anio(anioCorriente)
                    .pagada(false)
                    .transaccion(transaccion)
                    .build();

            cuotasAGuardar.add(cuota);

            // Lógica de avance mensual manual para asegurar consistencia con el frontend
            mesCorriente++;
            if (mesCorriente > 12) {
                mesCorriente = 1;
                anioCorriente++;
            }
        }

        // Guardado masivo para mejorar el rendimiento
        cuotaRepository.saveAll(cuotasAGuardar);

        return transaccion;
    }

    /**
     * Elimina una transacción y todas sus cuotas asociadas.
     * Realiza una validación previa para asegurar que la transacción pertenezca al
     * usuario autenticado.
     *
     * @param id      Identificador único de la transacción a eliminar.
     * @param usuario Usuario que solicita la eliminación.
     * @throws RuntimeException Si la transacción no existe o el usuario no es el
     *                          propietario.
     */
    @Transactional
    public void eliminarTransaccion(Long id, Usuario usuario) {
        Transaccion transaccion = transaccionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        if (!transaccion.getTarjeta().getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para eliminar esta transacción");
        }

        transaccionRepository.delete(transaccion);
    }

    /**
     * Lista las transacciones filtradas por tarjeta y un periodo específico
     * (mes/año). Devuelve un DTO que incluye si la cuota de dicho periodo está
     * pagada.
     * 
     * @param tarjetaId Identificador de la tarjeta.
     * @param mes       Mes del periodo a consultar.
     * @param anio      Año del periodo a consultar.
     * @param usuario   Usuario autenticado.
     * @return Lista de transacciones con detalle de pago de cuota.
     */
    public List<TransaccionDetalleResponse> listarTransacciones(Long tarjetaId, Integer mes, Integer anio,
            Usuario usuario) {
        Tarjeta tarjeta = tarjetaRepository.findById(tarjetaId)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        if (!tarjeta.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso para ver esta tarjeta");
        }

        List<Transaccion> transacciones = transaccionRepository.findByTarjetaAndCuotaMesAndAnio(tarjeta, mes, anio);

        return transacciones.stream().map(tx -> {
            Cuota cuotaPeriodo = tx.getCuotasAsociadas().stream()
                    .filter(c -> c.getMes().equals(mes) && c.getAnio().equals(anio))
                    .findFirst()
                    .orElse(null);

            boolean pagada = cuotaPeriodo != null && cuotaPeriodo.getPagada();
            Integer numCuota = cuotaPeriodo != null ? cuotaPeriodo.getNumeroCuota() : null;

            return TransaccionDetalleResponse.builder()
                    .id(tx.getId())
                    .descripcion(tx.getDescripcion())
                    .fecha(tx.getFecha())
                    .cuotas(tx.getCuotas())
                    .montoTotal(tx.getMontoTotal())
                    .montoCuota(tx.getMontoCuota())
                    .cuotaPagada(pagada)
                    .numeroCuota(numCuota)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Alterna el estado de pago de una cuota específica de una transacción.
     * Si todas las cuotas del periodo para esa tarjeta quedan pagadas, activa el
     * cierre automático del ciclo.
     *
     * @param tarjetaId ID de la tarjeta.
     * @param txId      ID de la transacción.
     * @param mes       Mes del periodo.
     * @param anio      Año del periodo.
     * @param usuario   Usuario autenticado.
     * @return Nuevo estado de pago de la cuota.
     */
    @Transactional
    public boolean alternarPagoCuota(Long tarjetaId, Long txId, Integer mes, Integer anio, Usuario usuario) {
        Tarjeta tarjeta = tarjetaRepository.findById(tarjetaId)
                .orElseThrow(() -> new RuntimeException("Tarjeta no encontrada"));

        if (!tarjeta.getUsuario().getId().equals(usuario.getId())) {
            throw new RuntimeException("No tienes permiso");
        }

        Transaccion transaccion = transaccionRepository.findById(txId)
                .orElseThrow(() -> new RuntimeException("Transacción no encontrada"));

        Cuota cuota = transaccion.getCuotasAsociadas().stream()
                .filter(c -> c.getMes().equals(mes) && c.getAnio().equals(anio))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cuota no encontrada para el periodo indicado"));

        cuota.setPagada(!cuota.getPagada());
        cuotaRepository.save(cuota);

        // Actualizamos el estado global del ciclo de la tarjeta
        actualizarEstadoCiclo(tarjeta, mes, anio);

        return cuota.getPagada();
    }

    /**
     * Verifica si todas las cuotas de una tarjeta en un periodo están pagadas
     * y actualiza el EstadoTarjeta correspondiente.
     */
    private void actualizarEstadoCiclo(Tarjeta tarjeta, Integer mes, Integer anio) {
        List<Cuota> cuotasPeriodo = cuotaRepository.findByTransaccionTarjetaUsuarioAndMesAndAnio(tarjeta.getUsuario(),
                mes,
                anio);

        List<Cuota> cuotasTarjeta = cuotasPeriodo.stream()
                .filter(c -> c.getTransaccion().getTarjeta().getId().equals(tarjeta.getId()))
                .collect(Collectors.toList());

        boolean todasPagadas = !cuotasTarjeta.isEmpty() && cuotasTarjeta.stream().allMatch(Cuota::getPagada);

        EstadoTarjeta estado = estadoTarjetaRepository.findByTarjetaAndMesAndAnio(tarjeta, mes, anio)
                .orElseGet(() -> {
                    EstadoTarjeta nuevo = new EstadoTarjeta();
                    nuevo.setTarjeta(tarjeta);
                    nuevo.setMes(mes);
                    nuevo.setAnio(anio);
                    return nuevo;
                });

        estado.setEstado(todasPagadas ? EstadoTarjeta.EstadoPago.PAGADO : EstadoTarjeta.EstadoPago.PENDIENTE);
        estadoTarjetaRepository.save(estado);
    }

    private LocalDate calcularPeriodoInicial(LocalDate fechaCompra, Integer diaCierre) {
        int diaC = diaCierre != null ? diaCierre : 31;
        int mes = fechaCompra.getMonthValue();
        int anio = fechaCompra.getYear();

        if (fechaCompra.getDayOfMonth() > diaC) {
            mes++;
            if (mes > 12) {
                mes = 1;
                anio++;
            }
        }
        return LocalDate.of(anio, mes, 1);
    }
}
