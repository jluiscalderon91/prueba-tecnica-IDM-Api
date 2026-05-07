package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

/**
 * Obtener todos los clientes activos
 * Logica de negocio para consultar clientes activos
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ObtenerClientesActivosUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    
    /**
     * Ejecuta el caso de uso de obtener clientes activos
     * 
     * @return Flux de clientes con estado ACTIVO
     */
    public Flux<Cliente> ejecutar() {
        log.info("Ejecutando caso de uso: Obtener clientes activos");
        return ClienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name())
                .doOnComplete(() -> log.info("Consulta de clientes activos completada"));
    }
}

