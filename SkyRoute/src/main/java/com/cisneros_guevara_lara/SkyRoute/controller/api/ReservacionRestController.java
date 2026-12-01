package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.ReservacionResponse;
import com.cisneros_guevara_lara.SkyRoute.model.*;
import com.cisneros_guevara_lara.SkyRoute.service.ReservacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reservaciones")
@RequiredArgsConstructor
public class ReservacionRestController {
    private final ReservacionService reservacionService;

    @PostMapping
    public ResponseEntity<ReservacionResponse> crear(
            @Valid @RequestBody ReservacionRequest request,
            Authentication authentication) {
        ReservacionResponse creada = reservacionService.crear(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @GetMapping
    public ResponseEntity<List<ReservacionResponse>> listarDelCliente(Authentication authentication) {
        return ResponseEntity.ok(reservacionService.listarDelCliente(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservacionResponse> obtenerDetalle(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(reservacionService.obtenerDetalle(id, authentication.getName()));
    }
}
