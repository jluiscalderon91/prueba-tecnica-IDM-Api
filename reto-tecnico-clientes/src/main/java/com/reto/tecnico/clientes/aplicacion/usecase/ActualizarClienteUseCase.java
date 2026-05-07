package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.exception.ClienteNoEncontradoException;
import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Actualizar un Cliente existente
 * Logica de negocio para actualizar clientes
 * Utiliza transacciones reactivas para garantizar consistencia
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ActualizarClienteUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    private final Validator validator;
    private final TransactionalOperator transactionalOperator;
    
    /**
     * Ejecuta el caso de uso de actualizar un cliente
     * Valida las reglas de negocio antes de persistir
     * Utiliza transacciones reactivas para garantizar atomicidad de la operacion
     * 
     * @param id ID del Cliente a actualizar
     * @param cliente Datos actualizados
     * @return Mono con el Cliente actualizado
     */
    public Mono<Cliente> ejecutar(Long id, Cliente cliente) {
        log.info("Ejecutando caso de uso: Actualizar Cliente con ID: {}", id);
        
        // Validacion de dominio
        Set<ConstraintViolation<Cliente>> violations = validator.validate(cliente);
        if (!violations.isEmpty()) {
            String errores = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining(", "));
            log.error("Errores de validacion: {}", errores);
            return Mono.error(new IllegalArgumentException("Errores de validacion: " + errores));
        }

        return transactionalOperator.transactional(
            ClienteRepository.findById(id)
                .switchIfEmpty(Mono.error(new ClienteNoEncontradoException(id)))
                .flatMap(clienteExistente -> {
                    cliente.setId(id);
                    return ClienteRepository.save(cliente)
                            .doOnSuccess(a -> log.info("Cliente actualizado exitosamente con ID: {}", a.getId()))
                            .doOnError(e -> log.error("Error al actualizar cliente: {}", e.getMessage()));
                })
        );
    }
}

