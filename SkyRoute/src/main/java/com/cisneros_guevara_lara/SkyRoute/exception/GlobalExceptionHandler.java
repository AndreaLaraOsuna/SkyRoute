package com.cisneros_guevara_lara.SkyRoute.exception;

import com.cisneros_guevara_lara.SkyRoute.dto.api.ErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // @Valid en los DTOs de entrada
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDTO> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .toList();

        ErrorDTO error = new ErrorDTO(
                LocalDateTime.now(),
                String.valueOf(HttpStatus.BAD_REQUEST.value()),
                "Error de validación en los datos enviados",
                detalles,
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(error);
    }

    // Credenciales incorrectas en el login
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorDTO> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {

        ErrorDTO error = new ErrorDTO(
                LocalDateTime.now(),
                String.valueOf(HttpStatus.UNAUTHORIZED.value()),
                "No autorizado",
                List.of("Correo o contraseña incorrectos"),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    // Errores de negocio
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorDTO> handleRuntime(
            RuntimeException ex, HttpServletRequest request) {

        ErrorDTO error = new ErrorDTO(
                LocalDateTime.now(),
                String.valueOf(HttpStatus.BAD_REQUEST.value()),
                "Solicitud inválida",
                List.of(ex.getMessage() != null ? ex.getMessage() : "Error en la operación"),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(error);
    }

    // Cualquier error inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDTO> handleGeneral(
            Exception ex, HttpServletRequest request) {

        ErrorDTO error = new ErrorDTO(
                LocalDateTime.now(),
                String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                "Error interno del servidor",
                List.of("Ocurrió un error inesperado al procesar la solicitud"),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
