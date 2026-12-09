package com.cisneros_guevara_lara.SkyRoute.config;

import com.cisneros_guevara_lara.SkyRoute.model.*;
import com.cisneros_guevara_lara.SkyRoute.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RutaRepository rutaRepository;
    private final AvionRepository avionRepository;
    private final VueloRepository vueloRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Insertar Rutas y Aviones si no existen
        if (rutaRepository.count() == 0 && avionRepository.count() == 0) {
            Ruta ruta1 = new Ruta();
            ruta1.setCodigo("SR-101");
            ruta1.setOrigen("Ciudad de México (MEX)");
            ruta1.setDestino("Monterrey (MTY)");
            ruta1.setDuracionMinutos(95);
            ruta1.setTarifa(2450.00);
            rutaRepository.save(ruta1);

            Ruta ruta2 = new Ruta();
            ruta2.setCodigo("SR-205");
            ruta2.setOrigen("Guadalajara (GDL)");
            ruta2.setDestino("Cancún (CUN)");
            ruta2.setDuracionMinutos(150);
            ruta2.setTarifa(3200.00);
            rutaRepository.save(ruta2);

            Avion avion1 = new Avion();
            avion1.setMatricula("XA-SKY01");
            avion1.setAsientos(180);
            avionRepository.save(avion1);

            Avion avion2 = new Avion();
            avion2.setMatricula("XA-SKY02");
            avion2.setAsientos(150);
            avionRepository.save(avion2);

            // Insertar Vuelos (separando LocalDate y LocalTime como en tu BD)
            Vuelo vuelo1 = new Vuelo();
            vuelo1.setRuta(ruta1);
            vuelo1.setAvion(avion1);
            vuelo1.setFecha(LocalDate.now().plusDays(15));
            vuelo1.setHoraSalida(LocalTime.of(8, 30));
            vueloRepository.save(vuelo1);

            Vuelo vuelo2 = new Vuelo();
            vuelo2.setRuta(ruta2);
            vuelo2.setAvion(avion2);
            vuelo2.setFecha(LocalDate.now().plusDays(10));
            vuelo2.setHoraSalida(LocalTime.of(14, 15));
            vueloRepository.save(vuelo2);
        }

        // Insertar Cliente y Administrador de prueba
        if (usuarioRepository.count() == 0) {
            Cliente cliente = new Cliente();
            cliente.setNombreCompleto("Ana López");
            cliente.setCorreo("cliente@skyroute.com");
            cliente.setContrasenia(passwordEncoder.encode("123456"));
            cliente.setRol("CLIENTE");
            cliente.setTelefono("6441234567");
            clienteRepository.save(cliente);

            Administrador admin = new Administrador();
            admin.setNombreCompleto("Admin SkyRoute");
            admin.setCorreo("admin@skyroute.com");
            admin.setContrasenia(passwordEncoder.encode("admin123"));
            admin.setRol("ADMIN");
            usuarioRepository.save(admin);
        }
    }
}
