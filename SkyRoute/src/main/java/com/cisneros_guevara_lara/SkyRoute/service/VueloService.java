package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.dto.api.VueloResponse;
import com.cisneros_guevara_lara.SkyRoute.model.Vuelo;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VueloService {
    private final VueloRepository vueloRepository;

    @Transactional(readOnly = true)
    public List<VueloResponse> listarVuelos(String origen, String destino, LocalDate fecha) {
        return vueloRepository.findAll().stream()
                .filter(v -> origen == null || origen.isBlank() ||
                        v.getRuta().getOrigen().equalsIgnoreCase(origen))
                .filter(v -> destino == null || destino.isBlank() ||
                        v.getRuta().getDestino().equalsIgnoreCase(destino))
                .filter(v -> fecha == null ||
                        v.getFecha().equals(fecha))
                .map(this::mapearAVueloResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VueloResponse obtenerPorId(Long id) {
        Vuelo vuelo = vueloRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vuelo no encontrado con id: " + id));

        return mapearAVueloResponse(vuelo);
    }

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
