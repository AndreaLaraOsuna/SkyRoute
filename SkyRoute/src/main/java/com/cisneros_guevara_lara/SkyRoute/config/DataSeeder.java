package com.cisneros_guevara_lara.SkyRoute.config;

import com.cisneros_guevara_lara.SkyRoute.model.*;
import com.cisneros_guevara_lara.SkyRoute.model.enums.EstadoReservacion;
import com.cisneros_guevara_lara.SkyRoute.model.enums.MetodoPago;
import com.cisneros_guevara_lara.SkyRoute.model.enums.TipoBloqueo;
import com.cisneros_guevara_lara.SkyRoute.model.enums.TipoPasajero;
import com.cisneros_guevara_lara.SkyRoute.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Datos de prueba. Las fechas son relativas a HOY, así que siempre hay vuelos futuros.
 * Para volver a cargarlos: DROP DATABASE skyroute_db; y reiniciar la app.
 *
 * USUARIOS (contraseña de todos los clientes: 123456)
 *   admin@skyroute.com / admin123 -> Administrador
 *   cliente@skyroute.com          -> Ana López: tiene una reserva en cada estado
 *   luis@skyroute.com             -> Luis Mendoza: algunas reservas
 *   carlos@skyroute.com           -> Carlos Ramírez: SIN reservas (para reservarle desde el admin)
 *   maria@skyroute.com            -> María Fernández: SIN reservas (para reservarle desde el admin)
 *
 * RESERVAS DE ANA
 *   SR-DEM001 PENDIENTE  vuelo mañana           -> ya puede hacer CHECK-IN (y todavía cancelar)
 *   SR-DEM002 PENDIENTE  vuelo en 2 días, 2 pax -> ya puede hacer CHECK-IN
 *   SR-DEM003 CONFIRMADA vuelo en 2 días        -> ya hizo check-in: no se puede cancelar
 *   SR-DEM004 PENDIENTE  vuelo en 12 días       -> check-in todavía NO disponible; sí se puede cancelar
 *   SR-DEM005 CANCELADA  vuelo en 5 días
 *   SR-DEM006 COMPLETADA vuelo de hace 2 días
 *
 * OTROS CASOS
 *   SR-DEM007 (Luis) CONFIRMADA vuelo mañana
 *   SR-DEM008 (Luis) PENDIENTE  vuelo en 7 días, 2 pax
 *   SR-DEM009 (Luis) PENDIENTE  vuelo de hace 2 días sin check-in -> la tarea automática de SkyRouteService la cancela sola
 *   Vuelo SR-420 en 5 días BLOQUEADO ("Mantenimiento programado"): no aparece en la búsqueda.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RutaRepository rutaRepository;
    private final AvionRepository avionRepository;
    private final VueloRepository vueloRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReservacionRepository reservacionRepository;
    private final BloqueoRepository bloqueoRepository;
    private final PasswordEncoder passwordEncoder;

    // Días (respecto a hoy) con vuelos de las rutas nuevas. Los negativos ya pasaron.
    // No se usan los días 10 y 15 porque ahí ya vuelan vuelo1 y vuelo2 con XA-SKY01 y XA-SKY02.
    private static final int[] DIAS_CON_VUELOS = {-2, 1, 2, 5, 7, 12, 21};

    @Override
    public void run(String... args) {
        // Vuelos nuevos por clave "RUTA@DIA" (ej. "SR-101@1" = SR-101 mañana), para las reservas
        Map<String, Vuelo> vuelos = new HashMap<>();
        boolean catalogoNuevo = false;
        boolean usuariosNuevos = false;
        Administrador admin = null;
        Cliente ana = null;
        Cliente luis = null;

        // Insertar Rutas y Aviones si no existen
        if (rutaRepository.count() == 0 && avionRepository.count() == 0) {
            catalogoNuevo = true;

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

            // Insertar Vuelos (separando LocalDate y LocalTime)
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

            Ruta ruta3 = crearRuta("SR-102", "Monterrey (MTY)", "Ciudad de México (MEX)", 95, 2450.00);
            Ruta ruta4 = crearRuta("SR-206", "Cancún (CUN)", "Guadalajara (GDL)", 150, 3200.00);
            Ruta ruta5 = crearRuta("SR-310", "Tijuana (TIJ)", "Guadalajara (GDL)", 190, 2890.00);
            Ruta ruta6 = crearRuta("SR-311", "Guadalajara (GDL)", "Tijuana (TIJ)", 190, 2890.00);
            Ruta ruta7 = crearRuta("SR-420", "Ciudad de México (MEX)", "Cancún (CUN)", 130, 2780.00);
            Ruta ruta8 = crearRuta("SR-421", "Cancún (CUN)", "Ciudad de México (MEX)", 130, 2780.00);
            Ruta ruta9 = crearRuta("SR-640", "Ciudad Obregón (CEN)", "Ciudad de México (MEX)", 150, 2350.00);
            Ruta ruta10 = crearRuta("SR-641", "Ciudad de México (MEX)", "Ciudad Obregón (CEN)", 150, 2350.00);

            Avion avion3 = crearAvion("XA-SKY03", 120);
            Avion avion4 = crearAvion("XA-SKY04", 186);
            crearAvion("XA-SKY05", 150);
            crearAvion("XA-SKY06", 174);

            for (int dia : DIAS_CON_VUELOS) {
                LocalDate fecha = LocalDate.now().plusDays(dia);
                // XA-SKY01: MEX -> MTY -> MEX -> CUN -> MEX
                vuelos.put("SR-101@" + dia, crearVuelo(ruta1, avion1, fecha, 7, 0));    // llega 08:35
                vuelos.put("SR-102@" + dia, crearVuelo(ruta3, avion1, fecha, 10, 0));   // llega 11:35
                vuelos.put("SR-420@" + dia, crearVuelo(ruta7, avion1, fecha, 13, 0));   // llega 15:10
                vuelos.put("SR-421@" + dia, crearVuelo(ruta8, avion1, fecha, 16, 30));  // llega 18:40
                // XA-SKY02: GDL -> CUN -> GDL
                vuelos.put("SR-205@" + dia, crearVuelo(ruta2, avion2, fecha, 8, 30));   // llega 11:00
                vuelos.put("SR-206@" + dia, crearVuelo(ruta4, avion2, fecha, 14, 15));  // llega 16:45
                // XA-SKY03: CEN -> MEX -> CEN
                vuelos.put("SR-640@" + dia, crearVuelo(ruta9, avion3, fecha, 6, 45));   // llega 09:15
                vuelos.put("SR-641@" + dia, crearVuelo(ruta10, avion3, fecha, 11, 0));  // llega 13:30
                // XA-SKY04: TIJ -> GDL -> TIJ
                vuelos.put("SR-310@" + dia, crearVuelo(ruta5, avion4, fecha, 9, 0));    // llega 12:10
                vuelos.put("SR-311@" + dia, crearVuelo(ruta6, avion4, fecha, 14, 0));   // llega 17:10
            }
        }

        // Insertar Cliente y Administrador de prueba
        if (usuarioRepository.count() == 0) {
            usuariosNuevos = true;

            Cliente cliente = new Cliente();
            cliente.setNombreCompleto("Ana López");
            cliente.setCorreo("cliente@skyroute.com");
            cliente.setContrasenia(passwordEncoder.encode("123456"));
            cliente.setRol("CLIENTE");
            cliente.setTelefono("6441234567");
            clienteRepository.save(cliente);
            ana = cliente;

            admin = new Administrador();
            admin.setNombreCompleto("Admin SkyRoute");
            admin.setCorreo("admin@skyroute.com");
            admin.setContrasenia(passwordEncoder.encode("admin123"));
            admin.setRol("ADMIN");
            usuarioRepository.save(admin);

            luis = crearCliente("Luis Mendoza", "luis@skyroute.com", "6449876543");
            crearCliente("Carlos Ramírez", "carlos@skyroute.com", "6441112233");   // sin reservas
            crearCliente("María Fernández", "maria@skyroute.com", "6623334455");   // sin reservas
        }

        if (catalogoNuevo && usuariosNuevos) {
            // Ana: una reserva en cada estado
            crearReservacion("SR-DEM001", ana, vuelos.get("SR-101@1"), EstadoReservacion.PENDIENTE, MetodoPago.TARJETA,
                    crearPasajero("Ana López", LocalDate.of(1998, 3, 14), "4A"));
            crearReservacion("SR-DEM002", ana, vuelos.get("SR-205@2"), EstadoReservacion.PENDIENTE, MetodoPago.PAYPAL,
                    crearPasajero("Ana López", LocalDate.of(1998, 3, 14), "6B"),
                    crearPasajero("Roberto López", LocalDate.of(1995, 8, 2), "6C"));
            crearReservacion("SR-DEM003", ana, vuelos.get("SR-640@2"), EstadoReservacion.CONFIRMADA, MetodoPago.TARJETA,
                    crearPasajero("Ana López", LocalDate.of(1998, 3, 14), "2A"));
            crearReservacion("SR-DEM004", ana, vuelos.get("SR-310@12"), EstadoReservacion.PENDIENTE, MetodoPago.APPLE_PAY,
                    crearPasajero("Ana López", LocalDate.of(1998, 3, 14), "10D"));
            crearReservacion("SR-DEM005", ana, vuelos.get("SR-102@5"), EstadoReservacion.CANCELADA, MetodoPago.TARJETA,
                    crearPasajero("Ana López", LocalDate.of(1998, 3, 14), "8E"));
            crearReservacion("SR-DEM006", ana, vuelos.get("SR-206@-2"), EstadoReservacion.COMPLETADA, MetodoPago.TARJETA,
                    crearPasajero("Ana López", LocalDate.of(1998, 3, 14), "12F"));

            // Luis
            crearReservacion("SR-DEM007", luis, vuelos.get("SR-420@1"), EstadoReservacion.CONFIRMADA, MetodoPago.TARJETA,
                    crearPasajero("Luis Mendoza", LocalDate.of(1990, 11, 23), "5C"));
            crearReservacion("SR-DEM008", luis, vuelos.get("SR-421@7"), EstadoReservacion.PENDIENTE, MetodoPago.PAYPAL,
                    crearPasajero("Luis Mendoza", LocalDate.of(1990, 11, 23), "15A"),
                    crearPasajero("Sofía Mendoza", LocalDate.of(2015, 6, 9), "15B"));
            // Vuelo que ya salió sin check-in: la tarea automática de SkyRouteService la cancela sola
            crearReservacion("SR-DEM009", luis, vuelos.get("SR-641@-2"), EstadoReservacion.PENDIENTE, MetodoPago.TARJETA,
                    crearPasajero("Luis Mendoza", LocalDate.of(1990, 11, 23), "3D"));

            // Un vuelo bloqueado (no tiene reservas)
            Bloqueo bloqueo = new Bloqueo();
            bloqueo.setTipo(TipoBloqueo.DIAS_COMPLETOS);
            bloqueo.setMotivo("Mantenimiento programado");
            bloqueo.setAdministrador(admin);
            bloqueo.setVuelo(vuelos.get("SR-420@5"));
            bloqueoRepository.save(bloqueo);
        }
    }

    // Auxiliares
    private Ruta crearRuta(String codigo, String origen, String destino, int duracionMinutos, double tarifa) {
        Ruta ruta = new Ruta();
        ruta.setCodigo(codigo);
        ruta.setOrigen(origen);
        ruta.setDestino(destino);
        ruta.setDuracionMinutos(duracionMinutos);
        ruta.setTarifa(tarifa);
        return rutaRepository.save(ruta);
    }

    private Avion crearAvion(String matricula, int asientos) {
        Avion avion = new Avion();
        avion.setMatricula(matricula);
        avion.setAsientos(asientos);
        return avionRepository.save(avion);
    }

    private Vuelo crearVuelo(Ruta ruta, Avion avion, LocalDate fecha, int hora, int minuto) {
        Vuelo vuelo = new Vuelo();
        vuelo.setRuta(ruta);
        vuelo.setAvion(avion);
        vuelo.setFecha(fecha);
        vuelo.setHoraSalida(LocalTime.of(hora, minuto));
        return vueloRepository.save(vuelo);
    }

    private Cliente crearCliente(String nombre, String correo, String telefono) {
        Cliente cliente = new Cliente();
        cliente.setNombreCompleto(nombre);
        cliente.setCorreo(correo);
        cliente.setContrasenia(passwordEncoder.encode("123456"));
        cliente.setRol("CLIENTE");
        cliente.setTelefono(telefono);
        return clienteRepository.save(cliente);
    }

    private Pasajero crearPasajero(String nombre, LocalDate fechaNacimiento, String asiento) {
        Pasajero pasajero = new Pasajero();
        pasajero.setNombreCompleto(nombre);
        pasajero.setFechaNacimiento(fechaNacimiento);
        pasajero.setNacionalidad("Mexicana");
        pasajero.setAsiento(asiento); // formato fila + letra (12A), igual que el storefront
        pasajero.setTipo(TipoPasajero.ADULTO);
        return pasajero;
    }

    // Mismo cálculo que SkyRouteService: tarifa x pasajeros + 16% de impuestos
    private void crearReservacion(String folio, Cliente cliente, Vuelo vuelo, EstadoReservacion estado,
                                  MetodoPago metodoPago, Pasajero... pasajeros) {
        double subtotal = vuelo.getRuta().getTarifa() * pasajeros.length;
        double impuestos = Math.round(subtotal * 0.16 * 100.0) / 100.0;

        Reservacion reservacion = new Reservacion();
        reservacion.setFolio(folio);
        reservacion.setFechaCreacion(LocalDateTime.now().minusDays(7));
        reservacion.setSubtotal(subtotal);
        reservacion.setCargoEquipaje(0.0);
        reservacion.setImpuestos(impuestos);
        reservacion.setTotal(subtotal + impuestos);
        reservacion.setMetodoPago(metodoPago);
        reservacion.setEstado(estado);
        reservacion.setCliente(cliente);
        reservacion.setVuelo(vuelo);
        for (Pasajero pasajero : pasajeros) {
            pasajero.setReservacion(reservacion);
            reservacion.getPasajeros().add(pasajero);
        }
        reservacionRepository.save(reservacion);
    }
}