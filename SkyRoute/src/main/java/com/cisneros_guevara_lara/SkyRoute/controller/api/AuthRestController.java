package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.model.Usuario;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.UsuarioRepository;
import com.cisneros_guevara_lara.SkyRoute.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.cisneros_guevara_lara.SkyRoute.dto.api.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // index.html / login
    @PostMapping("/sesiones")
    public ResponseEntity<LoginResponse> autenticar(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getContrasenia())
        );

        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol());

        return ResponseEntity.ok(new LoginResponse(token));
    }

    // registro.html
    @PostMapping("/usuarios")
    public ResponseEntity<LoginResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombreCompleto(request.getNombreCompleto());
        nuevoCliente.setCorreo(request.getCorreo());
        nuevoCliente.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        nuevoCliente.setRol("CLIENTE");

        Cliente guardado = clienteRepository.save(nuevoCliente);
        String token = jwtService.generarToken(guardado.getCorreo(), guardado.getRol());

        return ResponseEntity.status(HttpStatus.CREATED).body(new LoginResponse(token));
    }
}