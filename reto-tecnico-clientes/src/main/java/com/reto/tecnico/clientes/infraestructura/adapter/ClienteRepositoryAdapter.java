package com.reto.tecnico.clientes.infraestructura.adapter;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import com.reto.tecnico.clientes.infraestructura.repository.ClienteR2dbcRepository;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Adaptador que implementa el puerto de repositorio usando Spring Data R2DBC
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteRepositoryAdapter implements ClienteRepositoryPort {
    
    private final ClienteR2dbcRepository repository;
    private final DatabaseClient databaseClient;
    
    @Override
    public Mono<Cliente> save(Cliente cliente) {
        return repository.save(cliente);
    }
    
    @Override
    public Mono<Boolean> existsById(Long id) {
        return repository.existsById(id);
    }
    
    @Override
    public Flux<Cliente> findAllByEstado(String estado) {
        return repository.findAllByEstado(estado);
    }
    
    @Override
    public Mono<Long> obtenerMaximoId() {
        return repository.obtenerMaximoId();
    }
    
    @Override
    public Mono<Cliente> findById(Long id) {
        return repository.findById(id);
    }
    
    @Override
    public Mono<Long> countByEstado(String estado) {
        return repository.countByEstado(estado);
    }
    
    @Override
    public Flux<Cliente> busquedaAvanzada(String nombre, String apellido, Integer edadMin, Integer edadMax, 
                                         String sortBy, String sortDir) {
        StringBuilder sql = new StringBuilder("SELECT * FROM Cliente WHERE estado = 'ACTIVO'");
        
        // Agregar filtros dinámicamente
        if (esValido(nombre)) {
            sql.append(" AND LOWER(nombre) LIKE :nombre");
        }
        if (esValido(apellido)) {
            sql.append(" AND LOWER(apellido) LIKE :apellido");
        }
        if (edadMin != null) {
            sql.append(" AND edad >= :edadMin");
        }
        if (edadMax != null) {
            sql.append(" AND edad <= :edadMax");
        }
        
        // Agregar ordenamiento (sortBy y sortDir ya vienen validados del servicio)
        sql.append(" ORDER BY ").append(sortBy).append(" ").append(sortDir);
        
        log.debug("Query generada: {}", sql);
        
        // Construir query con parámetros
        return construirQueryConParametros(sql.toString(), nombre, apellido, edadMin, edadMax)
                .map(this::mapearCliente)
                .all();
    }
    
    @Override
    public Mono<Long> contarBusquedaAvanzada(String nombre, String apellido, Integer edadMin, Integer edadMax) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Cliente WHERE estado = 'ACTIVO'");
        
        // Agregar filtros dinámicamente
        if (esValido(nombre)) {
            sql.append(" AND LOWER(nombre) LIKE :nombre");
        }
        if (esValido(apellido)) {
            sql.append(" AND LOWER(apellido) LIKE :apellido");
        }
        if (edadMin != null) {
            sql.append(" AND edad >= :edadMin");
        }
        if (edadMax != null) {
            sql.append(" AND edad <= :edadMax");
        }
        
        log.debug("Query count generada: {}", sql);
        
        return construirQueryConParametros(sql.toString(), nombre, apellido, edadMin, edadMax)
                .map((row, metadata) -> row.get(0, Long.class))
                .one()
                .defaultIfEmpty(0L);
    }
    
    /**
     * Verifica si un string es válido (no nulo y no vacío)
     */
    private boolean esValido(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }
    
    /**
     * Construye y bind los parámetros a la query SQL
     */
    private DatabaseClient.GenericExecuteSpec construirQueryConParametros(
            String sql, String nombre, String apellido, Integer edadMin, Integer edadMax) {
        
        DatabaseClient.GenericExecuteSpec executeSpec = databaseClient.sql(sql);
        
        if (esValido(nombre)) {
            executeSpec = executeSpec.bind("nombre", "%" + nombre.toLowerCase() + "%");
        }
        if (esValido(apellido)) {
            executeSpec = executeSpec.bind("apellido", "%" + apellido.toLowerCase() + "%");
        }
        if (edadMin != null) {
            executeSpec = executeSpec.bind("edadMin", edadMin);
        }
        if (edadMax != null) {
            executeSpec = executeSpec.bind("edadMax", edadMax);
        }
        
        return executeSpec;
    }
    
    /**
     * Mapea un row de la base de datos a un objeto Cliente 
     */
    private Cliente mapearCliente(Row row, RowMetadata metadata) {
        String estadoStr = row.get("estado", String.class);
        return Cliente.builder()
                .id(row.get("id", Long.class))
                .nombre(row.get("nombre", String.class))
                .apellido(row.get("apellido", String.class))
                .edad(row.get("edad", Integer.class))
                .estado(EstadoCliente.valueOf(estadoStr))
                .build();
    }
}

