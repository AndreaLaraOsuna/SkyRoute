package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.dto.api.VueloResponse;
import com.cisneros_guevara_lara.SkyRoute.service.VueloService;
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
    private final VueloService vueloService;

    // vuelos.html -> resultados de la búsqueda de inicio.html
    // Ejemplo: GET /api/vuelos?origen=MEX&destino=MTY&fecha=2026-12-15
    @GetMapping
    public ResponseEntity<List<VueloResponse>> listarVuelos(
            @RequestParam(required = false) String origen,
            @RequestParam(required = false) String destino,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        return ResponseEntity.ok(vueloService.listarVuelos(origen, destino, fecha));
    }

    // reservar.html -> resumen del vuelo seleccionado
    @GetMapping("/{id}")
    public ResponseEntity<VueloResponse> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vueloService.obtenerPorId(id));
    }

    // asientos.html -> mapa de asientos (marca los ocupados como no seleccionables)
    // Ejemplo respuesta: ["1A", "3C", "7F"]
    @GetMapping("/{id}/asientos-ocupados")
    public ResponseEntity<List<String>> obtenerAsientosOcupados(@PathVariable Long id) {
        return ResponseEntity.ok(vueloService.asientosOcupados(id));
    }
}
