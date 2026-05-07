package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Guardar un nuevo cliente
 * Logica de negocio para crear clientes
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GuardarClienteUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    private final Validator validator;
    
    /**
     * Ejecuta el caso de uso de guardar un cliente
     * Valida las reglas de negocio antes de persistir
     * 
     * @param cliente Cliente a guardar
     * @return Mono con el Cliente guardado incluyendo su ID
     */
    public Mono<Cliente> ejecutar(Cliente cliente) {
        log.info("Ejecutando caso de uso: Guardar cliente");
        
        // Validacion de dominio
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        if (!violations.isEmpty()) {
            String errores = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
            log.error("Errores de validacion: {}", errores);
            return Mono.error(new IllegalArgumentException("Errores de validacion: " + errores));
        }
        
        return ClienteRepository.save(cliente)
                .doOnSuccess(a -> log.info("Cliente guardado exitosamente con ID: {}", a.getId()))
                .doOnError(e -> log.error("Error al guardar cliente: {}", e.getMessage()));
    }
}

