package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.exception.ClienteNoEncontradoException;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Eliminar logicamente un Cliente
 * Logica de negocio para eliminacion logica
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EliminarClienteLogicoUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    
    /**
     * Ejecuta el caso de uso de eliminar logicamente un cliente
     * 
     * @param id ID del Cliente a eliminar
     * @return Mono vacío
     */
    public Mono<Void> ejecutar(Long id) {
        log.info("Ejecutando caso de uso: Eliminar logicamente Cliente con ID: {}", id);
        
        return ClienteRepository.findById(id)
                .switchIfEmpty(Mono.error(new ClienteNoEncontradoException(id)))
                .flatMap(cliente -> {
                    cliente.setEstado(EstadoCliente.INACTIVO);
                    return ClienteRepository.save(cliente)
                            .doOnSuccess(c -> log.info("Cliente eliminado logicamente con ID: {}", c.getId()))
                            .then();
                });
    }
}

