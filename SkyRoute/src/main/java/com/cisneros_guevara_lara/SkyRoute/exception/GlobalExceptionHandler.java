package com.cisneros_guevara_lara.SkyRoute.exception;

import com.cisneros_guevara_lara.SkyRoute.dto.api.ErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Manejo centralizado de errores para que el cliente siempre reciba un ErrorDTO en JSON,
 * nunca un stacktrace.
 * Solo aplica a la API REST (controller.api): el panel admin maneja sus errores con páginas.
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.cisneros_guevara_lara.SkyRoute.controller.api")
public class GlobalExceptionHandler {

    // 400 - @Valid en los DTOs de entrada
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        return construir(HttpStatus.BAD_REQUEST, "Error de validación en los datos enviados", detalles, request);
    }

    // 400 - JSON mal formado o valor inválido para un enum (ej. "metodoPago": "BITCOIN")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDTO> handleJsonInvalido(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es válido",
                List.of("Revisa que el JSON esté bien formado y que los valores tengan el tipo correcto"), request);
    }

    // 400 - parámetro de URL con tipo incorrecto (ej. /api/vuelos/abc o fecha=15-12-2026)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorDTO> handleTipoIncorrecto(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "Parámetro inválido",
                List.of("El valor '" + ex.getValue() + "' no es válido para '" + ex.getName() + "'"), request);
    }

    // 400 - falta un parámetro obligatorio en la URL
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorDTO> handleParametroFaltante(
            MissingServletRequestParameterException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "Parámetro obligatorio faltante",
                List.of("Falta el parámetro '" + ex.getParameterName() + "'"), request);
    }

    // 400 - datos que rompen una regla de negocio (contraseñas no coinciden, asientos repetidos...)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDTO> handleArgumentoInvalido(
            IllegalArgumentException ex, HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "Solicitud inválida", List.of(mensajeDe(ex)), request);
    }

    // 401 - credenciales incorrectas en el login
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDTO> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {
        return construir(HttpStatus.UNAUTHORIZED, "No autorizado",
                List.of("Correo o contraseña incorrectos"), request);
    }

    // 404 - vuelo, reservación o cliente que no existe
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorDTO> handleNoEncontrado(
            RecursoNoEncontradoException ex, HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "Recurso no encontrado", List.of(mensajeDe(ex)), request);
    }

    // 404 - URL que no corresponde a ningún endpoint
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorDTO> handleRutaInexistente(
            NoResourceFoundException ex, HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "Recurso no encontrado",
                List.of("No existe el endpoint solicitado"), request);
    }

    // 405 - método HTTP no permitido (ej. DELETE /api/vuelos)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorDTO> handleMetodoNoPermitido(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return construir(HttpStatus.METHOD_NOT_ALLOWED, "Método no permitido",
                List.of("El método " + ex.getMethod() + " no está soportado en esta ruta"), request);
    }

    // 409 - conflicto con el estado actual (correo ya registrado, asiento ya ocupado,
    //       vuelo bloqueado, reservación que ya no está PENDIENTE...)
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorDTO> handleConflicto(
            IllegalStateException ex, HttpServletRequest request) {
        return construir(HttpStatus.CONFLICT, "Conflicto con el estado actual", List.of(mensajeDe(ex)), request);
    }

    // 401 - cualquier otro fallo de autenticación (cuenta deshabilitada, bloqueada...)
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDTO> handleAutenticacion(
            AuthenticationException ex, HttpServletRequest request) {
        return construir(HttpStatus.UNAUTHORIZED, "No autorizado",
                List.of("No se pudo iniciar sesión con esas credenciales"), request);
    }

    // 409 - la base de datos rechazó el cambio por una restricción (p. ej. dato duplicado)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDTO> handleIntegridad(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        return construir(HttpStatus.CONFLICT, "Conflicto con el estado actual",
                List.of("La operación entra en conflicto con datos existentes; intenta de nuevo"), request);
    }

    // 500 - cualquier error inesperado (incluye RuntimeException sin handler propio).
    // Se registra en el log para poder depurarlo; al cliente no se le manda el stacktrace.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> handleGeneral(
            Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor",
                List.of("Ocurrió un error inesperado al procesar la solicitud"), request);
    }

    private ResponseEntity<ErrorDTO> construir(HttpStatus status, String mensaje,
                                               List<String> detalles, HttpServletRequest request) {
        ErrorDTO error = new ErrorDTO(
                LocalDateTime.now(),
                String.valueOf(status.value()),
                mensaje,
                detalles,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(error);
    }

    private String mensajeDe(Exception ex) {
        return ex.getMessage() != null ? ex.getMessage() : "Error en la operación";
    }
}