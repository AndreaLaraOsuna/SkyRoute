package com.cisneros_guevara_lara.SkyRoute.dto.api;

import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** Body de PATCH /api/reservaciones/{id}/estado. Permitidos: CONFIRMADA (check-in) o CANCELADA. */
@Data
public class CambioEstadoRequest {

    @NotNull(message = "El estado es obligatorio (CONFIRMADA o CANCELADA)")
    private EstadoReservacion estado;
}