package com.cisneros_guevara_lara.SkyRoute.dto.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerfilClienteResponse {
    private Long id;
    private String nombreCompleto;
    private String correo;
    private String telefono;
}
