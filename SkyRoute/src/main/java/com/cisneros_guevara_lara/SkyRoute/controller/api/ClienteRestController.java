package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.dto.api.ActualizarPerfilRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.PerfilClienteResponse;
import com.cisneros_guevara_lara.SkyRoute.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteRestController {
    @Autowired
    private ClienteService clienteService;

    @GetMapping("/perfil")
    public ResponseEntity<PerfilClienteResponse> obtenerPerfil(Authentication authentication) {
        return ResponseEntity.ok(clienteService.obtenerPerfil(authentication.getName()));
    }

    @PutMapping("/perfil")
    public ResponseEntity<PerfilClienteResponse> actualizarPerfil(
            @Valid @RequestBody ActualizarPerfilRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(clienteService.actualizarPerfil(authentication.getName(), request));
    }
}
