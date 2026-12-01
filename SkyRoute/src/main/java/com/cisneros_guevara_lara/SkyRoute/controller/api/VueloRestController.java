package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.dto.api.VueloResponse;
import com.cisneros_guevara_lara.SkyRoute.model.Vuelo;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/vuelos")
@RequiredArgsConstructor
public class VueloRestController {
    private final VueloRepository vueloRepository;

    // Ejemplo: GET /api/vuelos?origen=MEX&destino=MTY&fecha=2026-12-15
    @GetMapping
    public ResponseEntity<List<VueloResponse>> listarVuelos(
            @RequestParam(required = false) String origen,
            @RequestParam(required = false) String destino,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        List<Vuelo> vuelos = vueloRepository.findAll();

        // Filtra en memoria si el frontend envió parámetros de búsqueda (ajusta los getters según el vuelo y ruta)
        List<VueloResponse> respuesta = vuelos.stream()
                .filter(v -> origen == null || origen.isBlank() ||
                        v.getRuta().getOrigen().equalsIgnoreCase(origen))
                .filter(v -> destino == null || destino.isBlank() ||
                        v.getRuta().getDestino().equalsIgnoreCase(destino))
                .filter(v -> fecha == null ||
                        v.getHoraSalida().equals(fecha))
                .map(this::mapearAVueloResponse)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    // detalle de un vuelo seleccionado
    @GetMapping("/{id}")
    public ResponseEntity<VueloResponse> obtenerPorId(@PathVariable Long id) {
        Vuelo vuelo = vueloRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado con id: " + id));

        return ResponseEntity.ok(mapearAVueloResponse(vuelo));
    }

    // Método auxiliar para convertir la entidad JPA Vuelo a VueloResponse
    private VueloResponse mapearAVueloResponse(Vuelo vuelo) {
        VueloResponse dto = new VueloResponse();
        dto.setId(vuelo.getId());
        dto.setOrigen(vuelo.getRuta().getOrigen());
        dto.setDestino(vuelo.getRuta().getDestino());
        dto.setHoraSalida(vuelo.getHoraSalida());
        dto.setFecha(vuelo.getFecha());
        dto.setCodigoRuta(vuelo.getRuta().getCodigo());
        dto.setDuracionMinutos(vuelo.getRuta().getDuracionMinutos());
        dto.setTarifa(vuelo.getRuta().getTarifa());
        dto.setAsientos(vuelo.getAvion().getAsientos());
        return dto;
    }
}
