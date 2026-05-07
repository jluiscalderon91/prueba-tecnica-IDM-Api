package com.reto.tecnico.clientes.infraestructura.repository;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Repositorio de Spring Data R2DBC para Cliente 
 */
@Repository
public interface ClienteR2dbcRepository extends ReactiveCrudRepository<Cliente, Long> {
    
    @Query("SELECT * FROM cliente WHERE estado = :estado")
    Flux<Cliente> findAllByEstado(String estado);
    
    @Query("SELECT COALESCE(MAX(id), 0) FROM cliente")
    Mono<Long> obtenerMaximoId();
    
    @Query("SELECT * FROM cliente WHERE id = :id")
    Mono<Cliente> buscarPorId(Long id);
    
    @Query("SELECT COUNT(*) FROM cliente WHERE estado = :estado")
    Mono<Long> countByEstado(String estado);
}

