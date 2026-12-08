package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.model.Reservacion;
import com.cisneros_guevara_lara.SkyRoute.repository.ReservacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminReservacionService {

    private final ReservacionRepository reservacionRepository;
    private final ClienteRepository clienteRepository;
    private final SkyRouteService skyRouteService;

    @Transactional(readOnly = true)
    public List<Reservacion> listarReservaciones(String q,
                                                 List<EstadoReservacion> estados,
                                                 LocalDate fechaInicio,
                                                 LocalDate fechaFin) {
        if (fechaInicio != null && fechaFin != null && fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio.");
        }

        // Texto vacío = sin filtro de texto
        String texto = (q == null || q.isBlank()) ? null : q.trim();

        // Sin estados marcados = todos los estados
        List<EstadoReservacion> filtroEstados = (estados == null || estados.isEmpty())
                ? Arrays.asList(EstadoReservacion.values())
                : estados;

        return reservacionRepository.filtrarParaAdmin(texto, filtroEstados, fechaInicio, fechaFin);
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarClientes(String q) {
        String filtro = (q == null || q.isBlank()) ? null : q.trim();
        return clienteRepository.buscarPorNombreOTelefono(filtro);
    }

    @Transactional(readOnly = true)
    public Cliente obtenerCliente(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Selecciona un cliente.");
        }
        return clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El cliente no existe."));
    }

    @Transactional(readOnly = true)
    public Reservacion obtenerReservacion(Long id) {
        return reservacionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("La reservación no existe."));
    }

    // Check in: PENDIENTE -> CONFIRMADA, desde 3 días antes del vuelo (mismas reglas que el storefront)
    @Transactional
    public void hacerCheckIn(Long id) {
        Reservacion reservacion = obtenerReservacion(id);
        skyRouteService.validarCheckIn(reservacion, LocalDateTime.now());
        reservacion.setEstado(EstadoReservacion.CONFIRMADA);
        reservacionRepository.save(reservacion);
    }

    // Cancelar: solo PENDIENTE, es decir, antes del check-in
    @Transactional
    public void cancelar(Long id) {
        Reservacion reservacion = obtenerReservacion(id);
        skyRouteService.validarCancelacion(reservacion);
        reservacion.setEstado(EstadoReservacion.CANCELADA);
        reservacionRepository.save(reservacion);
    }
}