package com.cisneros_guevara_lara.SkyRoute.service;

import com.cisneros_guevara_lara.SkyRoute.model.Avion;
import com.cisneros_guevara_lara.SkyRoute.model.Ruta;
import com.cisneros_guevara_lara.SkyRoute.model.Vuelo;
import com.cisneros_guevara_lara.SkyRoute.repository.AvionRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.RutaRepository;
import com.cisneros_guevara_lara.SkyRoute.repository.VueloRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AdminHorarioService {

    private final VueloRepository vueloRepository;
    private final RutaRepository rutaRepository;
    private final AvionRepository avionRepository;

    // Tiempo mínimo que un avión pasa en tierra entre un vuelo y el siguiente
    // (desembarque, limpieza, combustible y abordaje)
    public static final int MINUTOS_EN_TIERRA = 60;

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Transactional(readOnly = true)
    public List<Vuelo> listarVuelosProximos() {
        return vueloRepository.findByFechaGreaterThanEqualOrderByFechaAscHoraSalidaAsc(LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Ruta> listarRutas() {
        return rutaRepository.findAll(Sort.by("codigo"));
    }

    @Transactional(readOnly = true)
    public List<Avion> listarAviones() {
        return avionRepository.findAll(Sort.by("matricula"));
    }

    @Transactional
    public Vuelo programar(Long rutaId, Long avionId, LocalDate fecha, LocalTime hora) {
        if (rutaId == null) {
            throw new IllegalArgumentException("Selecciona una ruta.");
        }
        if (avionId == null) {
            throw new IllegalArgumentException("Selecciona un avión.");
        }
        validarFechaFutura(fecha, hora);

        Ruta ruta = rutaRepository.findById(rutaId)
                .orElseThrow(() -> new IllegalArgumentException("La ruta no existe."));
        Avion avion = avionRepository.findById(avionId)
                .orElseThrow(() -> new IllegalArgumentException("El avión no existe."));

        // El avión debe estar libre todo el vuelo (salida -> llegada + tiempo en tierra)
        validarAvionDisponible(avion, ruta, fecha, hora, List.of());

        Vuelo vuelo = new Vuelo();
        vuelo.setRuta(ruta);
        vuelo.setAvion(avion);
        vuelo.setFecha(fecha);
        vuelo.setHoraSalida(hora);
        return vueloRepository.save(vuelo);
    }


    /** Pone la misma fecha y hora nueva a todos los vuelos seleccionados. Regresa cuántos cambió. */
    @Transactional
    public int reprogramar(List<Long> vueloIds, LocalDate fecha, LocalTime hora) {
        if (vueloIds == null || vueloIds.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos un vuelo.");
        }
        validarFechaFutura(fecha, hora);

        List<Vuelo> vuelos = vueloRepository.findAllById(vueloIds);

        // Misma regla que al programar: el avión debe estar libre durante todo el vuelo.
        // Se revisa todo antes de cambiar nada: si hay un conflicto, no se mueve ningún vuelo.
        Set<Long> avionesUsados = new HashSet<>();
        for (Vuelo vuelo : vuelos) {
            Avion avion = vuelo.getAvion();
            // 1) Dos de los vuelos seleccionados usan el mismo avión: saldrían juntos
            if (!avionesUsados.add(avion.getId())) {
                throw new IllegalStateException("Seleccionaste más de un vuelo del avión " + avion.getMatricula()
                        + "; no pueden salir los dos a la misma fecha y hora.");
            }
            // 2) Se encimaría con otro vuelo de ese avión (los seleccionados no cuentan: también se mueven)
            validarAvionDisponible(avion, vuelo.getRuta(), fecha, hora, vueloIds);
        }

        for (Vuelo vuelo : vuelos) {
            vuelo.setFecha(fecha);
            vuelo.setHoraSalida(hora);
        }
        vueloRepository.saveAll(vuelos);
        return vuelos.size();
    }

    // AUXILIARES

    /**
     * Lanza IllegalStateException si el avión ya tiene un vuelo que se encima con el nuevo.
     * Cada vuelo ocupa al avión desde su salida hasta su llegada + MINUTOS_EN_TIERRA.
     * Dos vuelos se enciman si uno sale antes de que el otro deje libre el avión.
     *
     * @param ignorar ids de vuelos que no cuentan (los que se están reprogramando)
     */
    private void validarAvionDisponible(Avion avion, Ruta ruta, LocalDate fecha, LocalTime hora,
                                        Collection<Long> ignorar) {
        LocalDateTime salida = LocalDateTime.of(fecha, hora);
        LocalDateTime libre = salida.plusMinutes(ruta.getDuracionMinutos() + MINUTOS_EN_TIERRA);

        // Un vuelo dura menos de un día, así que basta con revisar el día anterior, el mismo y el siguiente
        List<Vuelo> otros = vueloRepository.findByAvionIdAndFechaBetween(
                avion.getId(), fecha.minusDays(1), fecha.plusDays(1));

        for (Vuelo otro : otros) {
            if (ignorar.contains(otro.getId())) {
                continue;
            }
            LocalDateTime otroSalida = LocalDateTime.of(otro.getFecha(), otro.getHoraSalida());
            LocalDateTime otroLlegada = otroSalida.plusMinutes(otro.getRuta().getDuracionMinutos());
            LocalDateTime otroLibre = otroLlegada.plusMinutes(MINUTOS_EN_TIERRA);

            if (salida.isBefore(otroLibre) && otroSalida.isBefore(libre)) {
                throw new IllegalStateException("El avión " + avion.getMatricula() + " está ocupado con el vuelo "
                        + otro.getRuta().getCodigo() + " (sale " + otroSalida.format(FORMATO)
                        + ", llega " + otroLlegada.format(FORMATO) + "). Necesita " + MINUTOS_EN_TIERRA
                        + " min en tierra entre vuelos.");
            }
        }
    }

    private void validarFechaFutura(LocalDate fecha, LocalTime hora) {
        if (fecha == null || hora == null) {
            throw new IllegalArgumentException("Selecciona la fecha y la hora.");
        }
        if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha y hora deben ser posteriores a este momento.");
        }
    }
}