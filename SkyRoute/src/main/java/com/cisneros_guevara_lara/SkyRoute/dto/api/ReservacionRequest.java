package com.cisneros_guevara_lara.SkyRoute.dto.api;

import com.cisneros_guevara_lara.SkyRoute.model.enums.MetodoPago;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ReservacionRequest {

    @NotNull(message = "El vuelo es obligatorio")
    private Long vueloId;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodoPago;

    @NotEmpty(message = "Debes registrar al menos un pasajero")
    @Size(max = 4, message = "Puedes registrar máximo 4 pasajeros por reservación")
    @Valid
    private List<PasajeroRequest> pasajeros;

}
