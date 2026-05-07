package com.reto.tecnico.clientes.interfaz.exception;

import com.reto.tecnico.clientes.dominio.exception.ClienteNoEncontradoException;
import com.reto.tecnico.clientes.dominio.exception.ClienteYaExisteException;
import com.reto.tecnico.clientes.interfaz.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Manejador global de excepciones
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @Value("${spring.profiles.active:dev}")
    private String activeProfile;
    
    /**
     * Maneja la excepcion cuando un Cliente ya existe
     */
    @ExceptionHandler(ClienteYaExisteException.class)
    public ResponseEntity<ErrorResponse> handleClienteYaExisteException(ClienteYaExisteException ex) {
        log.error("Error: Cliente ya existe - {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .mensaje(ex.getMessage())
                .codigo(HttpStatus.CONFLICT.value())
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    /**
     * Maneja la excepcion cuando no se encuentra un cliente
     */
    @ExceptionHandler(ClienteNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handleClienteNoEncontradoException(ClienteNoEncontradoException ex) {
        log.error("Error: Cliente no encontrado - {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .mensaje(ex.getMessage())
                .codigo(HttpStatus.NOT_FOUND.value())
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    /**
     * Maneja errores de validacion de Bean Validation
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(WebExchangeBindException ex) {
        log.error("Error de validacion: {}", ex.getMessage());
        
        String errores = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> {
                    String campo = error instanceof FieldError ? ((FieldError) error).getField() : error.getObjectName();
                    return campo + ": " + error.getDefaultMessage();
                })
                .collect(Collectors.joining("; "));
        
        ErrorResponse error = ErrorResponse.builder()
                .mensaje("Error de validacion: " + errores)
                .codigo(HttpStatus.BAD_REQUEST.value())
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    /**
     * Maneja excepciones genÃ©ricas no controladas
     * En produccion oculta detalles sensibles
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneralException(Exception ex) {
        log.error("Error inesperado: ", ex);
        
        // En produccion no exponer detalles internos
        String mensaje = isProduction() 
            ? "Error interno del servidor. Por favor contacte al administrador."
            : "Error interno del servidor: " + ex.getMessage();
        
        ErrorResponse error = ErrorResponse.builder()
                .mensaje(mensaje)
                .codigo(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .timestamp(LocalDateTime.now())
                .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    /**
     * Verifica si el perfil activo es produccion
     */
    private boolean isProduction() {
        return "prod".equalsIgnoreCase(activeProfile);
    }
}

