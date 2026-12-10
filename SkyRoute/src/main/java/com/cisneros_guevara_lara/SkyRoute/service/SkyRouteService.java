package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.exception.RecursoNoEncontradoException;
import com.cisneros_guevara_lara.SkyRoute.model.*;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import com.cisneros_guevara_lara.SkyRoute.model.enums.MetodoPago;
import com.cisneros_guevara_lara.SkyRoute.model.enums.TipoBloqueo;
import com.cisneros_guevara_lara.SkyRoute.model.enums.TipoPasajero;
import com.cisneros_guevara_lara.SkyRoute.repository.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class SkyRouteService {

    @Autowired
    UsuarioRepository usuarioRepository;

    @Autowired
    VueloRepository vueloRepository;

    @Autowired
    ReservacionRepository reservacionRepository;

    @Autowired
    BloqueoRepository bloqueoRepository;

    @Autowired
    RutaRepository rutaRepository;

    @Autowired
    AvionRepository avionRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Transactional
    public Cliente registrarCliente(String nombreCompleto, String correo, String telefono, String contrasenia) {
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException("El correo ya está registrado.");
        }
        Cliente cliente = new Cliente();
        cliente.setNombreCompleto(nombreCompleto);
        cliente.setCorreo(correo);
        cliente.setTelefono(telefono);
        cliente.setContrasenia(passwordEncoder.encode(contrasenia));
        cliente.setRol("CLIENTE");
        return usuarioRepository.save(cliente);
    }

    @Transactional(readOnly = true)
    public Usuario buscarUsuarioPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
    }

    // ==================== VUELOS Y RUTAS ====================

    @Transactional(readOnly = true)
    public List<String> listarOrigenes() {
        return rutaRepository.listarOrigenes();
    }

    @Transactional(readOnly = true)
    public List<String> listarDestinos() {
        return rutaRepository.listarDestinos();
    }

    @Transactional(readOnly = true)
    public List<Vuelo> buscarVuelos(String origen, String destino, LocalDate fechaIda) {
        String origenFiltro = (origen != null && !origen.isBlank()) ? origen.trim() : null;
        String destinoFiltro = (destino != null && !destino.isBlank()) ? destino.trim() : null;

        return vueloRepository.buscarVuelosDisponibles(origenFiltro, destinoFiltro, fechaIda);
    }

    @Transactional(readOnly = true)
    public Vuelo obtenerVueloPorId(Long vueloId) {
        return vueloRepository.findById(vueloId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vuelo no encontrado con id: " + vueloId));
    }

    @Transactional(readOnly = true)
    public List<String> obtenerAsientosOcupados(Long vueloId) {
        return reservacionRepository.obtenerAsientosOcupados(vueloId);
    }

    // Fecha y hora de salida juntas
    public LocalDateTime salidaDelVuelo(Vuelo vuelo) {
        return LocalDateTime.of(vuelo.getFecha(), vuelo.getHoraSalida());
    }

    public boolean vueloYaSalio(Vuelo vuelo, LocalDateTime ahora) {
        return !ahora.isBefore(salidaDelVuelo(vuelo));
    }

    // ==================== REGLAS DE LA RESERVACIÓN ====================
    // PENDIENTE  -> se crea así al confirmar el pago.
    // CONFIRMADA -> al hacer check-in: desde 3 días antes de la salida y antes de que el vuelo salga.
    // CANCELADA  -> solo desde PENDIENTE, es decir, antes de hacer check-in.
    //               También automático si el vuelo sale y nunca se hizo check-in.
    // COMPLETADA -> automático cuando sale el vuelo de una reservación CONFIRMADA.
    // Las usan la API del storefront (ReservacionService) y el panel admin (AdminReservacionService).

    public static final int DIAS_ANTES_CHECKIN = 3;

    private static final java.time.format.DateTimeFormatter FORMATO_FECHA_HORA =
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy 'a las' HH:mm");

    public LocalDateTime aperturaCheckIn(Reservacion reservacion) {
        return salidaDelVuelo(reservacion.getVuelo()).minusDays(DIAS_ANTES_CHECKIN);
    }

    public boolean puedeHacerCheckIn(Reservacion reservacion, LocalDateTime ahora) {
        return motivoNoCheckIn(reservacion, ahora) == null;
    }

    public boolean puedeCancelar(Reservacion reservacion) {
        return motivoNoCancelacion(reservacion) == null;
    }

    /** Lanza IllegalStateException (409 en la API) si no se puede hacer check-in. */
    public void validarCheckIn(Reservacion reservacion, LocalDateTime ahora) {
        String motivo = motivoNoCheckIn(reservacion, ahora);
        if (motivo != null) {
            throw new IllegalStateException(motivo);
        }
    }

    /** Lanza IllegalStateException (409 en la API) si no se puede cancelar. */
    public void validarCancelacion(Reservacion reservacion) {
        String motivo = motivoNoCancelacion(reservacion);
        if (motivo != null) {
            throw new IllegalStateException(motivo);
        }
    }

    private String motivoNoCheckIn(Reservacion reservacion, LocalDateTime ahora) {
        EstadoReservacion estado = reservacion.getEstado();
        if (estado == EstadoReservacion.CONFIRMADA) {
            return "Ya se hizo el check-in de esta reservación.";
        }
        if (estado != EstadoReservacion.PENDIENTE) {
            return "La reservación está " + estado + "; solo se puede hacer check-in a una reservación PENDIENTE.";
        }
        if (vueloYaSalio(reservacion.getVuelo(), ahora)) {
            return "El vuelo ya salió; no se puede hacer check-in.";
        }
        LocalDateTime apertura = aperturaCheckIn(reservacion);
        if (ahora.isBefore(apertura)) {
            return "El check-in se habilita " + DIAS_ANTES_CHECKIN + " días antes del vuelo (a partir del "
                    + apertura.format(FORMATO_FECHA_HORA) + ").";
        }
        return null;
    }

    private String motivoNoCancelacion(Reservacion reservacion) {
        EstadoReservacion estado = reservacion.getEstado();
        if (estado == EstadoReservacion.CONFIRMADA) {
            return "Ya se hizo el check-in; la reservación ya no se puede cancelar.";
        }
        if (estado != EstadoReservacion.PENDIENTE) {
            return "La reservación está " + estado + "; solo se puede cancelar una reservación PENDIENTE.";
        }
        return null;
    }

    // Automático: cada minuto revisa las reservaciones cuyo vuelo ya llegó a su fecha y hora de salida.
    //   CONFIRMADA (hizo check-in)    -> COMPLETADA
    //   PENDIENTE  (no hizo check-in) -> CANCELADA
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cerrarReservacionesDeVuelosSalidos() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Reservacion> activas = reservacionRepository.findByEstadoInAndVueloFechaLessThanEqual(
                List.of(EstadoReservacion.PENDIENTE, EstadoReservacion.CONFIRMADA), ahora.toLocalDate());

        for (Reservacion reservacion : activas) {
            if (!vueloYaSalio(reservacion.getVuelo(), ahora)) {
                continue;
            }
            if (reservacion.getEstado() == EstadoReservacion.CONFIRMADA) {
                reservacion.setEstado(EstadoReservacion.COMPLETADA);
            } else {
                reservacion.setEstado(EstadoReservacion.CANCELADA);
            }
        }
    }

    // ==================== RESERVACIONES ====================

    @Transactional
    public Reservacion crearReservacion(String correoCliente,
                                        Long vueloId,
                                        String nombrePasajero,
                                        LocalDate fechaNacimiento,
                                        String nacionalidad,
                                        String asiento,
                                        MetodoPago metodoPago) {
        Usuario usuario = buscarUsuarioPorCorreo(correoCliente);
        if (!(usuario instanceof Cliente cliente)) {
            throw new IllegalStateException("Solo un cliente puede realizar reservaciones.");
        }

        Vuelo vuelo = obtenerVueloPorId(vueloId);

        if (bloqueoRepository.existsByVueloId(vueloId)) {
            throw new IllegalStateException("Este vuelo fue bloqueado y ya no admite reservas.");
        }

        List<String> ocupados = reservacionRepository.obtenerAsientosOcupados(vueloId);
        if (ocupados.contains(asiento)) {
            throw new IllegalStateException("El asiento " + asiento + " ya fue ocupado.");
        }

        double subtotal = vuelo.getRuta().getTarifa();
        double cargoEquipaje = 0.0;
        double impuestos = Math.round(subtotal * 0.16 * 100.0) / 100.0;
        double total = subtotal + cargoEquipaje + impuestos;

        Reservacion reservacion = new Reservacion();
        reservacion.setFolio("SR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        reservacion.setFechaCreacion(LocalDateTime.now());
        reservacion.setSubtotal(subtotal);
        reservacion.setCargoEquipaje(cargoEquipaje);
        reservacion.setImpuestos(impuestos);
        reservacion.setTotal(total);
        reservacion.setMetodoPago(metodoPago);
        reservacion.setEstado(EstadoReservacion.PENDIENTE);
        reservacion.setCliente(cliente);
        reservacion.setVuelo(vuelo);

        Pasajero pasajero = new Pasajero();
        pasajero.setNombreCompleto(nombrePasajero);
        pasajero.setFechaNacimiento(fechaNacimiento);
        pasajero.setNacionalidad(nacionalidad);
        pasajero.setAsiento(asiento);
        pasajero.setTipo(TipoPasajero.ADULTO);
        pasajero.setReservacion(reservacion);

        reservacion.getPasajeros().add(pasajero);

        return reservacionRepository.save(reservacion);
    }

    @Transactional(readOnly = true)
    public List<Reservacion> listarReservacionesDeCliente(String correoCliente) {
        Usuario usuario = buscarUsuarioPorCorreo(correoCliente);
        return reservacionRepository.findByClienteIdOrderByFechaCreacionDesc(usuario.getId());
    }

    @Transactional
    public void hacerCheckIn(Long reservacionId, String correoCliente) {
        Reservacion reservacion = reservacionRepository.findById(reservacionId)
                .orElseThrow(() -> new IllegalArgumentException("Reservación no encontrada."));
        if (!reservacion.getCliente().getCorreo().equals(correoCliente)) {
            throw new SecurityException("No tienes permiso sobre esta reservación.");
        }
        reservacion.setEstado(EstadoReservacion.CONFIRMADA);
        reservacionRepository.save(reservacion);
    }

    @Transactional
    public void cancelarReservacion(Long reservacionId, String correoCliente) {
        Reservacion reservacion = reservacionRepository.findById(reservacionId)
                .orElseThrow(() -> new IllegalArgumentException("Reservación no encontrada."));
        if (!reservacion.getCliente().getCorreo().equals(correoCliente)) {
            throw new SecurityException("No tienes permiso sobre esta reservación.");
        }
        reservacion.setEstado(EstadoReservacion.CANCELADA);
        reservacionRepository.save(reservacion);
    }

    @Transactional(readOnly = true)
    public List<String> obtenerTopDestinos() {
        List<String> topDestinos = new ArrayList<>(
                reservacionRepository.findTopDestinosMasReservados(EstadoReservacion.CANCELADA)
        );

        if (topDestinos.size() < 3) {
            for (String destino : listarDestinos()) {
                if (!topDestinos.contains(destino)) {
                    topDestinos.add(destino);
                    if (topDestinos.size() == 3) {
                        break;
                    }
                }
            }
        }

        return topDestinos.stream().limit(3).toList();
    }

    // ==================== BLOQUEOS (ADMIN) ====================

    @Transactional(readOnly = true)
    public List<Bloqueo> listarBloqueos() {
        return bloqueoRepository.findAllByOrderByFechaBloqueoDesc();
    }

    @Transactional
    public Bloqueo bloquearVuelo(Long vueloId, String correoAdmin, TipoBloqueo tipo, String motivo) {
        if (bloqueoRepository.existsByVueloId(vueloId)) {
            throw new IllegalStateException("Este vuelo ya está bloqueado.");
        }
        Vuelo vuelo = obtenerVueloPorId(vueloId);
        Usuario usuario = buscarUsuarioPorCorreo(correoAdmin);
        if (!(usuario instanceof Administrador admin)) {
            throw new SecurityException("Solo un administrador puede bloquear vuelos.");
        }

        Bloqueo bloqueo = new Bloqueo();
        bloqueo.setVuelo(vuelo);
        bloqueo.setAdministrador(admin);
        bloqueo.setTipo(tipo);
        bloqueo.setMotivo(motivo);
        bloqueo.setFechaBloqueo(LocalDateTime.now());
        return bloqueoRepository.save(bloqueo);
    }

    @Transactional
    public void desbloquearVuelo(Long bloqueoId) {
        bloqueoRepository.deleteById(bloqueoId);
    }

    @Transactional
    public Reservacion crearReservacionMultiple(String correoCliente,
                                                Long vueloId,
                                                List<String> nombres,
                                                List<LocalDate> nacimientos,
                                                List<String> nacionalidades,
                                                List<String> asientos,
                                                MetodoPago metodoPago) {

        Cliente cliente = (Cliente) buscarUsuarioPorCorreo(correoCliente);
        // Con bloqueo de fila: evita que dos reservaciones simultáneas tomen el mismo asiento
        Vuelo vuelo = vueloRepository.buscarParaReservar(vueloId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vuelo no encontrado con id: " + vueloId));

        if (vueloYaSalio(vuelo, LocalDateTime.now())) {
            throw new IllegalStateException("El vuelo ya salió; no admite reservaciones.");
        }
        if (bloqueoRepository.existsByVueloId(vueloId)) {
            throw new IllegalStateException("Este vuelo fue bloqueado y ya no admite reservas.");
        }
        if (nombres.size() != asientos.size() || nacimientos.size() != asientos.size()
                || nacionalidades.size() != asientos.size()) {
            throw new IllegalArgumentException("Cada pasajero debe tener nombre, fecha de nacimiento, nacionalidad y asiento.");
        }
        validarAsientosDelAvion(asientos, vuelo.getAvion().getAsientos());

        List<String> ocupados = obtenerAsientosOcupados(vueloId);
        for (String asiento : asientos) {
            if (ocupados.contains(asiento)) {
                throw new IllegalStateException("El asiento " + asiento + " ya fue ocupado.");
            }
        }

        double subtotal = vuelo.getRuta().getTarifa() * asientos.size();
        double impuestos = Math.round(subtotal * 0.16 * 100.0) / 100.0;
        double total = subtotal + impuestos;

        Reservacion reservacion = new Reservacion();
        reservacion.setFolio("SR-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        reservacion.setFechaCreacion(java.time.LocalDateTime.now());
        reservacion.setSubtotal(subtotal);
        reservacion.setCargoEquipaje(0.0);
        reservacion.setImpuestos(impuestos);
        reservacion.setTotal(total);
        reservacion.setMetodoPago(metodoPago);
        reservacion.setEstado(EstadoReservacion.PENDIENTE); // Usa el mismo valor que ya tienes en crearReservacion
        reservacion.setCliente(cliente);
        reservacion.setVuelo(vuelo);

        for (int i = 0; i < asientos.size(); i++) {
            Pasajero pasajero = new Pasajero();
            pasajero.setNombreCompleto(nombres.get(i));
            pasajero.setFechaNacimiento(nacimientos.get(i));
            pasajero.setNacionalidad(nacionalidades.get(i));
            pasajero.setAsiento(asientos.get(i));
            pasajero.setTipo(TipoPasajero.ADULTO);
            pasajero.setReservacion(reservacion);
            reservacion.getPasajeros().add(pasajero);
        }

        return reservacionRepository.save(reservacion);
    }

    // 6 asientos por fila (A-F), así que el avión tiene capacidad / 6 filas.
    private static final Pattern FORMATO_ASIENTO =
            Pattern.compile("^([1-9][0-9]*)([A-F])$");

    private void validarAsientosDelAvion(List<String> asientos, int capacidadAvion) {
        int filas = capacidadAvion / 6;
        for (String asiento : asientos) {
            Matcher m = FORMATO_ASIENTO.matcher(asiento == null ? "" : asiento);
            if (!m.matches()) {
                throw new IllegalArgumentException("El asiento '" + asiento
                        + "' no es válido. Usa el número de fila seguido de la letra (A-F), por ejemplo 12A.");
            }
            int fila = Integer.parseInt(m.group(1));
            if (fila > filas) {
                throw new IllegalArgumentException("El asiento " + asiento
                        + " no existe en este avión (tiene " + filas + " filas).");
            }
        }
    }

    /**
     * ¿Para qué cliente es esta reserva?
     * - Si en sesión hay un cliente: para él mismo.
     * - Si en sesión hay un admin: para el cliente que eligió en Nueva Reservación.
     * - Si es admin y no eligió cliente: null.
     */
    @Transactional(readOnly = true)
    public Cliente obtenerClienteParaReserva(String correoSesion, Long clienteIdElegidoPorAdmin) {
        Usuario usuario = buscarUsuarioPorCorreo(correoSesion);
        if (usuario instanceof Cliente cliente) {
            return cliente;
        }
        if (usuario instanceof Administrador && clienteIdElegidoPorAdmin != null) {
            return usuarioRepository.findById(clienteIdElegidoPorAdmin)
                    .filter(u -> u instanceof Cliente)
                    .map(u -> (Cliente) u)
                    .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
        }
        return null;
    }
}