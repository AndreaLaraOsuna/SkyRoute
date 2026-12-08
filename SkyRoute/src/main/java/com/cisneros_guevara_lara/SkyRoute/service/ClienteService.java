package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.dto.api.ActualizarPerfilRequest;
import com.cisneros_guevara_lara.SkyRoute.dto.api.PerfilClienteResponse;
import com.cisneros_guevara_lara.SkyRoute.exception.RecursoNoEncontradoException;
import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import com.cisneros_guevara_lara.SkyRoute.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {
    private final ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public PerfilClienteResponse obtenerPerfil(String correo) {
        Cliente cliente = clienteRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        return mapearAPerfilResponse(cliente);
    }

    @Transactional
    public PerfilClienteResponse actualizarPerfil(String correo, ActualizarPerfilRequest request) {
        Cliente cliente = clienteRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        cliente.setNombreCompleto(request.getNombreCompleto().trim());
        cliente.setTelefono(request.getTelefono().trim());

        Cliente actualizado = clienteRepository.save(cliente);
        return mapearAPerfilResponse(actualizado);
    }

    private PerfilClienteResponse mapearAPerfilResponse(Cliente cliente) {
        return new PerfilClienteResponse(
                cliente.getId(),
                cliente.getNombreCompleto(),
                cliente.getCorreo(),
                cliente.getTelefono()
        );
    }
}
