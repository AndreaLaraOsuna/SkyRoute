package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.dto.api.PasajeroRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.PasajeroResponse;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionResponse;
import com.cisneros_guevara_lara.SkyRoute.model.*;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.ReservacionRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservaciones")
@RequiredArgsConstructor
public class ReservacionRestController {
    private final ReservacionRepository reservacionRepository;
    private final VueloRepository vueloRepository;
    private final ClienteRepository clienteRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<ReservacionResponse> crear(
            @Valid @RequestBody ReservacionRequest request,
            Authentication authentication) {

        Cliente cliente = clienteRepository.findByCorreo(authentication.getName())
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

        // Mapear los pasajeros de la petición hacia la entidad JPA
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

        // Calcula el total multiplicando la tarifa de la ruta por la cantidad de pasajeros
        double total = vuelo.getRuta().getTarifa() * pasajeros.size();
        reservacion.setTotal(total);

        Reservacion guardada = reservacionRepository.save(reservacion);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapearAResponse(guardada));
    }


    @GetMapping
    public ResponseEntity<List<ReservacionResponse>> listarDelCliente(Authentication authentication) {
        Cliente cliente = clienteRepository.findByCorreo(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        List<ReservacionResponse> respuesta = reservacionRepository.findAll().stream()
                .filter(r -> r.getCliente().getId().equals(cliente.getId()))
                .map(this::mapearAResponse)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservacionResponse> obtenerDetalle(
            @PathVariable Long id,
            Authentication authentication) {

        Reservacion reservacion = reservacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservación no encontrada"));

        if (!reservacion.getCliente().getCorreo().equals(authentication.getName())) {
            throw new RuntimeException("No tienes permiso para ver esta reservación");
        }

        return ResponseEntity.ok(mapearAResponse(reservacion));
    }

    private ReservacionResponse mapearAResponse(Reservacion r) {
        ReservacionResponse dto = new ReservacionResponse();
        dto.setId(r.getId());
        dto.setFolio(r.getFolio());
        dto.setEstado(r.getEstado());
        dto.setTotal(r.getTotal());
        dto.setFechaCreacion(r.getFechaCreacion());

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
