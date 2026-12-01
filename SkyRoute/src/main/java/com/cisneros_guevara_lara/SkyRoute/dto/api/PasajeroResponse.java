package com.cisneros_guevara_lara.SkyRoute.dto.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PasajeroResponse {

    private Long id;
    private String nombreCompleto;
    private String nacionalidad;
    private String asiento;
}
