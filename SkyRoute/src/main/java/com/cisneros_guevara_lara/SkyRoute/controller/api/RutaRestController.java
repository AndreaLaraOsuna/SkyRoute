package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.service.SkyRouteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Datos de la pantalla inicio.html. Públicos: SecurityConfig ya permite GET /api/rutas/**.
 */
@RestController
@RequestMapping("/api/rutas")
@RequiredArgsConstructor
public class RutaRestController {
    private final SkyRouteService skyRouteService;

    // inicio.html -> select "Origen" del buscador
    @GetMapping("/origenes")
    public ResponseEntity<List<String>> listarOrigenes() {
        return ResponseEntity.ok(skyRouteService.listarOrigenes());
    }

    // inicio.html -> select "Destino" del buscador
    @GetMapping("/destinos")
    public ResponseEntity<List<String>> listarDestinos() {
        return ResponseEntity.ok(skyRouteService.listarDestinos());
    }

    // inicio.html -> sección de destinos más populares (tarjetas con foto)
    @GetMapping("/destinos-populares")
    public ResponseEntity<List<String>> listarDestinosPopulares() {
        return ResponseEntity.ok(skyRouteService.obtenerTopDestinos());
    }
}