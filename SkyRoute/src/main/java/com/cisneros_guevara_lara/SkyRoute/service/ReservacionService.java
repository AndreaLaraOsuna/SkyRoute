package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.dto.api.PasajeroRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.PasajeroResponse;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionResponse;
import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.model.Pasajero;
import com.cisneros_guevara_lara.SkyRoute.model.Reservacion;
import com.cisneros_guevara_lara.SkyRoute.model.Vuelo;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.ReservacionRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservacionService {
    private final ReservacionRepository reservacionRepository;
    private final VueloRepository vueloRepository;
    private final ClienteRepository clienteRepository;

    @Transactional
    public ReservacionResponse crear(ReservacionRequest request, String correoCliente) {
        Cliente cliente = clienteRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        Vuelo vuelo = vueloRepository.findById(request.getVueloId())
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado"));

        Reservacion reservacion = new Reservacion();
        reservacion.setCliente(cliente);
        reservacion.setVuelo(vuelo);
        reservacion.setFolio("SR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        reservacion.setFechaCreacion(LocalDateTime.now());
        reservacion.setEstado(EstadoReservacion.CONFIRMADA);
        reservacion.setMetodoPago(request.getMetodoPago());
        reservacion.setSubtotal(request.getSubtotal());
        reservacion.setCargoEquipaje(request.getCargoEquipaje());
        reservacion.setImpuestos(request.getImpuestos());
        reservacion.setTotal(request.getTotal());

        List<Pasajero> pasajeros = new ArrayList<>();
        for (PasajeroRequest pReq : request.getPasajeros()) {
            Pasajero pasajero = new Pasajero();
            pasajero.setNombreCompleto(pReq.getNombreCompleto());
            pasajero.setFechaNacimiento(pReq.getFechaNacimiento());
            pasajero.setNacionalidad(pReq.getNacionalidad());
            pasajero.setAsiento(pReq.getAsiento());
            pasajero.setReservacion(reservacion);
            pasajeros.add(pasajero);
        }
        reservacion.setPasajeros(pasajeros);

        double total = vuelo.getRuta().getTarifa() * pasajeros.size();
        reservacion.setTotal(total);

        Reservacion guardada = reservacionRepository.save(reservacion);
        return mapearAResponse(guardada);
    }

    @Transactional(readOnly = true)
    public List<ReservacionResponse> listarDelCliente(String correoCliente) {
        Cliente cliente = clienteRepository.findByCorreo(correoCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        return reservacionRepository.findAll().stream()
                .filter(r -> r.getCliente().getId().equals(cliente.getId()))
                .map(this::mapearAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservacionResponse obtenerDetalle(Long id, String correoCliente) {
        Reservacion reservacion = reservacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservación no encontrada"));

        if (!reservacion.getCliente().getCorreo().equals(correoCliente)) {
            throw new RuntimeException("No tienes permiso para ver esta reservación");
        }

        return mapearAResponse(reservacion);
    }

    private ReservacionResponse mapearAResponse(Reservacion r) {
        ReservacionResponse dto = new ReservacionResponse();
        dto.setId(r.getId());
        dto.setFolio(r.getFolio());
        dto.setEstado(r.getEstado());
        dto.setTotal(r.getTotal());
        dto.setFechaCreacion(r.getFechaCreacion());
        dto.setSubtotal(r.getSubtotal());
        dto.setMetodoPago(r.getMetodoPago());
        dto.setCargoEquipaje(r.getCargoEquipaje());
        dto.setImpuestos(r.getImpuestos());

        List<PasajeroResponse> pasajerosDto = r.getPasajeros().stream().map(p -> {
            PasajeroResponse pDto = new PasajeroResponse();
            pDto.setId(p.getId());
            pDto.setNombreCompleto(p.getNombreCompleto());
            pDto.setAsiento(p.getAsiento());
            return pDto;
        }).toList();

        dto.setPasajeros(pasajerosDto);
        return dto;
    }
}
