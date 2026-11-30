package com.cisneros_guevara_lara.SkyRoute.controller.api;

import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.model.Usuario;
import com.cisneros_guevara_lara.SkyRoute.repository.UsuarioRepository;
import com.cisneros_guevara_lara.SkyRoute.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.cisneros_guevara_lara.SkyRoute.dto.api.LoginResponse;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/sesiones")
    public ResponseEntity<LoginResponse> autenticar(@Valid @RequestBody LoginRequest request) {
        // Valida credenciales contra Spring Security
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getPassword())
        );

        // Busca el usuario para extraer sus datos y generar el token
        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtService.generateToken(usuario);

        return ResponseEntity.ok(new LoginResponse(token, usuario.getCorreo(), usuario.getRol().name()));
    }

    // Pantalla: registro.html
    @PostMapping("/usuarios")
    public ResponseEntity<LoginResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado");
        }

        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombreCompleto(request.getNombre());
        nuevoCliente.setCorreo(request.getCorreo());
        nuevoCliente.setContrasenia(passwordEncoder.encode(request.getPassword()));

        Usuario guardado = usuarioRepository.save(nuevoCliente);
        String token = jwtService.generateToken(guardado);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LoginResponse(token, guardado.getCorreo(), "CLIENTE"));
    }
}