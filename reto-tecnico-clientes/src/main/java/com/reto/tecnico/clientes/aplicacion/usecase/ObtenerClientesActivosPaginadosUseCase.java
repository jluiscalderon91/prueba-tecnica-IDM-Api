package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Obtener clientes activos con paginacion
 * Logica de negocio para consultas paginadas
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ObtenerClientesActivosPaginadosUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    
    /**
     * Ejecuta el caso de uso de obtener clientes activos paginados
     * 
     * @param paginacion Parámetros de paginacion
     * @return Flux de clientes activos paginados
     */
    public Flux<Cliente> ejecutar(Paginacion paginacion) {
        log.info("Ejecutando caso de uso: Obtener clientes activos paginados - Página: {}, TamaÃ±o: {}", 
                paginacion.getPagina(), paginacion.getTamanio());
        
        return ClienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name())
                .skip(paginacion.calcularOffset())
                .take(paginacion.getTamanio())
                .doOnComplete(() -> log.info("Consulta paginada completada"));
    }
    
    /**
     * Cuenta el total de clientes activos
     * 
     * @return Mono con el conteo total
     */
    public Mono<Long> contarTotal() {
        log.info("Ejecutando caso de uso: Contar clientes activos");
        return ClienteRepository.countByEstado(EstadoCliente.ACTIVO.name())
                .doOnSuccess(count -> log.info("Total de clientes activos: {}", count));
    }
}

