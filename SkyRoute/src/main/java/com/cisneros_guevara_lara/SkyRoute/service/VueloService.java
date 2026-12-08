package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.dto.api.VueloResponse;
import com.cisneros_guevara_lara.SkyRoute.exception.RecursoNoEncontradoException;
import com.cisneros_guevara_lara.SkyRoute.model.Vuelo;
import com.cisneros_guevara_lara.SkyRoute.repository.BloqueoRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VueloService {
    private final VueloRepository vueloRepository;
    private final BloqueoRepository bloqueoRepository;
    private final SkyRouteService skyRouteService;

    @Transactional(readOnly = true)
    public List<VueloResponse> listarVuelos(String origen, String destino, LocalDate fecha) {
        // Solo vuelos que todavía no salen (incluye la hora, no solo la fecha)
        LocalDateTime ahora = LocalDateTime.now();
        return skyRouteService.buscarVuelos(origen, destino, fecha).stream()
                .filter(v -> !skyRouteService.vueloYaSalio(v, ahora))
                .filter(v -> !bloqueoRepository.existsByVueloId(v.getId()))
                .map(VueloResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public VueloResponse obtenerPorId(Long id) {
        return VueloResponse.de(buscar(id));
    }

    @Transactional(readOnly = true)
    public List<String> asientosOcupados(Long id) {
        buscar(id);
        return skyRouteService.obtenerAsientosOcupados(id);
    }

    private Vuelo buscar(Long id) {
        return vueloRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vuelo no encontrado con id: " + id));
    }
}
