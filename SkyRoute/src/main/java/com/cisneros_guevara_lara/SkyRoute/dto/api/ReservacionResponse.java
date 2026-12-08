package com.cisneros_guevara_lara.SkyRoute.dto.api;

import com.cisneros_guevara_lara.SkyRoute.model.Reservacion;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import com.cisneros_guevara_lara.SkyRoute.model.enums.MetodoPago;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReservacionResponse {

    private Long id;
    private String folio;
    private EstadoReservacion estado;
    private LocalDateTime fechaCreacion;
    private MetodoPago metodoPago;
    private double subtotal;
    private double impuestos;
    private double total;
    private Double cargoEquipaje;
    private VueloResponse vuelo;
    private List<PasajeroResponse> pasajeros;

    // Reglas calculadas en el servidor (SkyRouteService) para que el storefront solo muestre los botones válidos
    private boolean puedeHacerCheckIn;
    private boolean puedeCancelar;
    private LocalDateTime aperturaCheckIn;

    public static ReservacionResponse de(Reservacion r, boolean puedeHacerCheckIn, boolean puedeCancelar,
                                         LocalDateTime aperturaCheckIn) {
        return new ReservacionResponse(r.getId(), r.getFolio(), r.getEstado(), r.getFechaCreacion(), r.getMetodoPago(),
                r.getSubtotal(), r.getImpuestos(), r.getTotal(), r.getCargoEquipaje(), VueloResponse.de(r.getVuelo()),
                r.getPasajeros().stream()
                        .map(p -> new PasajeroResponse(p.getId(), p.getNombreCompleto(), p.getNacionalidad(), p.getAsiento()))
                        .toList(),
                puedeHacerCheckIn, puedeCancelar, aperturaCheckIn);
    }
}
