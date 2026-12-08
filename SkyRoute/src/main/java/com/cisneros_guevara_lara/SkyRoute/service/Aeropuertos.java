package com.cisneros_guevara_lara.SkyRoute.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Ciudades que opera la aerolínea y su código IATA de aeropuerto.
 */
public final class Aeropuertos {

    private static final Map<String, String> CODIGOS = Map.ofEntries(
            Map.entry("Buenos Aires", "EZE"),
            Map.entry("Cancún", "CUN"),
            Map.entry("Ciudad de México", "MEX"),
            Map.entry("Ciudad Obregón", "CEN"),
            Map.entry("Guadalajara", "GDL"),
            Map.entry("Hermosillo", "HMO"),
            Map.entry("Los Mochis", "LMM"),
            Map.entry("Madrid", "MAD"),
            Map.entry("Mazatlán", "MZT"),
            Map.entry("Monterrey", "MTY"),
            Map.entry("Tijuana", "TIJ")
    );

    private Aeropuertos() {
    }

    public static List<String> ciudades() {
        return new ArrayList<>(CODIGOS.keySet());
    }

    public static String codigo(String ciudad) {
        if (ciudad == null || ciudad.isBlank()) {
            return "---";
        }
        ciudad = ciudad.trim();
        // Las rutas del DataSeeder traen el código en el nombre: "Ciudad de México (MEX)"
        if (ciudad.endsWith(")") && ciudad.contains("(")) {
            return ciudad.substring(ciudad.lastIndexOf('(') + 1, ciudad.length() - 1);
        }
        // Ciudad que no está en la lista: sus 3 primeras letras
        return CODIGOS.getOrDefault(ciudad, ciudad.substring(0, Math.min(3, ciudad.length())).toUpperCase());
    }
}
