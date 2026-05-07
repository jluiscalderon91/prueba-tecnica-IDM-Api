package com.reto.tecnico.clientes.dominio.port;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Puerto de salida para la persistencia, eliminacion y consultas de clientes
 */
public interface ClienteRepositoryPort {
    
    Mono<Cliente> save(Cliente cliente);
    
    Mono<Boolean> existsById(Long id);
    
    Flux<Cliente> findAllByEstado(String estado);
    
    Mono<Long> obtenerMaximoId();
    
    Mono<Cliente> findById(Long id);
    
    Mono<Long> countByEstado(String estado);
    
    Flux<Cliente> busquedaAvanzada(String nombre, String apellido, Integer edadMin, Integer edadMax, String sortBy, String sortDir);
    
    Mono<Long> contarBusquedaAvanzada(String nombre, String apellido, Integer edadMin, Integer edadMax);
}

