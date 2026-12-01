package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.dto.api.PasajeroRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionResponse;
import com.cisneros_guevara_lara.SkyRoute.exception.RecursoNoEncontradoException;
import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.model.Reservacion;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.ReservacionRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservacionService {
    private final ReservacionRepository reservacionRepository;
    private final VueloRepository vueloRepository;
    private final ClienteRepository clienteRepository;
    private final SkyRouteService skyRouteService;

    @Transactional
    public ReservacionResponse crear(ReservacionRequest request, String correoCliente) {
        clienteRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
        vueloRepository.findById(request.getVueloId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Vuelo no encontrado con id: " + request.getVueloId()));

        List<PasajeroRequest> pasajeros = request.getPasajeros();
        List<String> asientos = pasajeros.stream().map(p -> p.getAsiento().trim().toUpperCase()).toList();
        if (new HashSet<>(asientos).size() != asientos.size()) {
            throw new IllegalArgumentException("Hay asientos repetidos en la reservación");
        }

        Reservacion guardada = skyRouteService.crearReservacionMultiple(
                correoCliente,
                request.getVueloId(),
                pasajeros.stream().map(p -> p.getNombreCompleto().trim()).toList(),
                pasajeros.stream().map(PasajeroRequest::getFechaNacimiento).toList(),
                pasajeros.stream().map(p -> p.getNacionalidad().trim()).toList(),
                asientos,
                request.getMetodoPago());

        return ReservacionResponse.de(guardada);
    }

    @Transactional(readOnly = true)
    public List<ReservacionResponse> listarDelCliente(String correoCliente) {
        Cliente cliente = clienteRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        return reservacionRepository.findByClienteIdOrderByFechaCreacionDesc(cliente.getId()).stream()
                .map(ReservacionResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservacionResponse obtenerDetalle(Long id, String correoCliente) {
        return ReservacionResponse.de(buscarPropia(id, correoCliente));
    }

    // mis-reservas.html -> botones "Check-in" (CONFIRMADA) y "Cancelar" (CANCELADA)
    // Misma regla que el panel admin: solo se modifica una reservación PENDIENTE.
    @Transactional
    public ReservacionResponse cambiarEstado(Long id, String correoCliente, EstadoReservacion nuevoEstado) {
        Reservacion reservacion = buscarPropia(id, correoCliente);

        if (nuevoEstado != EstadoReservacion.CONFIRMADA && nuevoEstado != EstadoReservacion.CANCELADA) {
            throw new IllegalArgumentException("Solo puedes cambiar el estado a CONFIRMADA (check-in) o CANCELADA");
        }
        if (reservacion.getEstado() != EstadoReservacion.PENDIENTE) {
            throw new IllegalStateException("La reservación está " + reservacion.getEstado()
                    + "; solo se puede modificar una reservación PENDIENTE");
        }

        reservacion.setEstado(nuevoEstado);
        return ReservacionResponse.de(reservacionRepository.save(reservacion));
    }

    // Si no existe o es de otro cliente responde 404 (así no se revela que existe)
    private Reservacion buscarPropia(Long id, String correoCliente) {
        Reservacion reservacion = reservacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reservación no encontrada"));
        if (!reservacion.getCliente().getCorreo().equals(correoCliente)) {
            throw new RecursoNoEncontradoException("Reservación no encontrada");
        }
        return reservacion;
    }
}
