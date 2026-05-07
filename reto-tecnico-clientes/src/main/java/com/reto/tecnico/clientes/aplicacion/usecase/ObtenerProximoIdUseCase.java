package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Obtener el proximo ID disponible
 * Logica de negocio para generacion de IDs
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ObtenerProximoIdUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    
    /**
     * Ejecuta el caso de uso de obtener proximo ID
     * 
     * @return Mono con el proximo ID disponible
     */
    public Mono<Long> ejecutar() {
        log.info("Ejecutando caso de uso: Obtener proximo ID disponible");
        return ClienteRepository.obtenerMaximoId()
                .map(maxId -> maxId + 1)
                .defaultIfEmpty(1L)
                .doOnSuccess(id -> log.info("Proximo ID disponible: {}", id));
    }
}

