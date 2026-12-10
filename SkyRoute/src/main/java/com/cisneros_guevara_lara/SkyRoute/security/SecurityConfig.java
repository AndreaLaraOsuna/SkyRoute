package com.cisneros_guevara_lara.SkyRoute.security;

import com.cisneros_guevara_lara.SkyRoute.model.Administrador;
import com.cisneros_guevara_lara.SkyRoute.model.Usuario;
import com.cisneros_guevara_lara.SkyRoute.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import com.cisneros_guevara_lara.SkyRoute.model.Cliente;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Order(0)
    public SecurityFilterChain apiFilterChain(HttpSecurity http,
                                              JwtService jwtService,
                                              UserDetailsService userDetailsService,
                                              @Value("${skyroute.cors.origenes:http://localhost:5500,http://127.0.0.1:5500}") List<String> origenesFrontend) throws Exception {
        http
                .securityMatcher("/api/**")
                // CORS: deja que el storefront se sirva desde otro origen (ej. Live Server en :5500)
                .cors(cors -> cors.configurationSource(corsApi(origenesFrontend)))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                        // Públicos
                        .requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/rutas/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/vuelos/**").permitAll()
                        // Todo lo demás (ej. /api/reservaciones/**): JWT de un cliente
                        .anyRequest().hasRole("CLIENTE")
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                escribirError(request, response, 401, "Debes iniciar sesión: falta el token o no es válido"))
                        .accessDeniedHandler((request, response, e) ->
                                escribirError(request, response, 403, "No tienes permiso para acceder a este recurso"))
                )
                .addFilterBefore(new JwtAuthFilter(jwtService, userDetailsService),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Orígenes (esquema + host + puerto) desde los que el navegador puede llamar a la API.
     * Se configuran en application.properties (skyroute.cors.origenes). Sin esto, si el frontend
     * corre en otro puerto, el navegador bloquea los fetch ("blocked by CORS policy").
     */
    private static CorsConfigurationSource corsApi(List<String> origenes) {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(origenes);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setMaxAge(3600L); // el navegador recuerda la respuesta del preflight (OPTIONS) por 1 hora

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    private static void escribirError(jakarta.servlet.http.HttpServletRequest request,
                                      jakarta.servlet.http.HttpServletResponse response,
                                      int status, String mensaje) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(String.format(
                "{\"fecha\":\"%s\",\"estado\":\"%d\",\"mensaje\":\"%s\",\"detalles\":[],\"uri\":\"%s\"}",
                java.time.LocalDateTime.now(), status, mensaje, request.getRequestURI()
        ));
    }

    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http,
                                                UsuarioRepository usuarioRepository,
                                                PasswordEncoder passwordEncoder) throws Exception {
        UserDetailsService soloAdministradores = correo -> {
            Usuario usuario = usuarioRepository.findByCorreo(correo)
                    .filter(u -> u instanceof Administrador)
                    .orElseThrow(() -> new UsernameNotFoundException("Administrador no encontrado: " + correo));
            return User.builder()
                    .username(usuario.getCorreo())
                    .password(usuario.getContrasenia())
                    .roles("ADMIN")
                    .build();
        };
        DaoAuthenticationProvider adminProvider = new DaoAuthenticationProvider(soloAdministradores);
        adminProvider.setPasswordEncoder(passwordEncoder);

        http
                .securityMatcher("/admin/**", "/admin")
                .authenticationManager(new ProviderManager(adminProvider))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/login").permitAll()
                        .anyRequest().hasRole("ADMIN")
                )
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .usernameParameter("correo")
                        .passwordParameter("contrasenia")
                        .defaultSuccessUrl("/admin/reservaciones", true)
                        .failureUrl("/admin/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(request -> "/admin/logout".equals(request.getServletPath())
                                && "POST".equalsIgnoreCase(request.getMethod()))
                        .logoutSuccessUrl("/admin/login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((request, response, e) ->
                                response.sendRedirect(request.getContextPath() + "/admin/login?denegado=true"))
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/js/**", "/imgs/**", "/*.html").permitAll()
                        .requestMatchers("/", "/login", "/registro", "/iniciar-sesion", "/inicio", "/vuelos", "/contacto", "/error").permitAll()
                        .requestMatchers("/reservar", "/asientos", "/pago", "/confirmar-reserva", "/reserva-confirmada")
                        .hasAnyRole("CLIENTE", "ADMIN")
                        .anyRequest().hasRole("CLIENTE")
                )
                .formLogin(form -> form
                        .loginPage("/login")                     // Coincide con @GetMapping({"/", "/login"})
                        .loginProcessingUrl("/iniciar-sesion")   // Intercepta el POST del formulario de index.html
                        .usernameParameter("correo")             // Ajusta si en index.html el input tiene otro name
                        .passwordParameter("contrasenia")        // Ajusta si en index.html el input tiene otro name
                        .defaultSuccessUrl("/inicio", true)      // Redirige a /inicio (si fuera "/" volvería al login)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((request, response, e) ->
                                response.sendRedirect(request.getContextPath() + "/login?denegado=true"))
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(request -> "/logout".equals(request.getServletPath())
                                && ("GET".equalsIgnoreCase(request.getMethod()) || "POST".equalsIgnoreCase(request.getMethod())))
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarioRepository) {
        return correo -> {
            Usuario usuario = usuarioRepository.findByCorreo(correo)
                    .filter(u -> u instanceof Cliente)
                    .orElseThrow(() -> new UsernameNotFoundException("Cliente no encontrado: " + correo));

            return User.builder()
                    .username(usuario.getCorreo())
                    .password(usuario.getContrasenia())
                    .roles("CLIENTE")
                    .build();
        };
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}
