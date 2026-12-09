package com.cisneros_guevara_lara.SkyRoute.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
        registry.addViewController("/login").setViewName("forward:/index.html");
        registry.addViewController("/registro").setViewName("forward:/registro.html");
        registry.addViewController("/inicio").setViewName("forward:/inicio.html");
        registry.addViewController("/vuelos").setViewName("forward:/vuelos.html");
        registry.addViewController("/reservar").setViewName("forward:/reservar.html");
        registry.addViewController("/asientos").setViewName("forward:/asientos.html");
        registry.addViewController("/pago").setViewName("forward:/pago.html");
        registry.addViewController("/reserva-confirmada").setViewName("forward:/reserva-confirmada.html");
        registry.addViewController("/mis-reservas").setViewName("forward:/mis-reservas.html");
        registry.addViewController("/contacto").setViewName("forward:/contacto.html");
    }
}
