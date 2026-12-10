package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.dto.api.LoginRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.LoginResponse;
import com.cisneros_guevara_lara.SkyRoute.dto.api.RegistroRequest;
import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.model.Usuario;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.UsuarioRepository;
import com.cisneros_guevara_lara.SkyRoute.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse autenticar(LoginRequest request) {
        String correo = normalizarCorreo(request.getCorreo());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(correo, request.getContrasenia())
        );

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos"));

        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getRol());
        return new LoginResponse(token);
    }

    @Transactional
    public LoginResponse registrar(RegistroRequest request) {
        if (!request.getContrasenia().equals(request.getConfirmarContrasenia())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        String correo = normalizarCorreo(request.getCorreo());
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalStateException("El correo ya está registrado");
        }

        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setNombreCompleto(request.getNombreCompleto().trim());
        nuevoCliente.setCorreo(correo);
        nuevoCliente.setContrasenia(passwordEncoder.encode(request.getContrasenia()));
        nuevoCliente.setTelefono(request.getTelefono());
        nuevoCliente.setRol("CLIENTE");

        Cliente guardado = clienteRepository.save(nuevoCliente);
        String token = jwtService.generarToken(guardado.getCorreo(), guardado.getRol());

        return new LoginResponse(token);
    }

    // Los correos se guardan y se buscan en minúsculas: Ana@correo.com y ana@correo.com son la misma cuenta
    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase();
    }
}
