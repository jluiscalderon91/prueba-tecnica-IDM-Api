package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.CriteriosBusqueda;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Busqueda avanzada de clientes
 * Logica de negocio para busquedas complejas con filtros
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BuscarClientesAvanzadaUseCase {
    
    private final ClienteRepositoryPort ClienteRepository;
    
    /**
     * Ejecuta el caso de uso de busqueda avanzada
     * 
     * @param criterios Criterios de busqueda
     * @param paginacion Parametros de paginacion
     * @return Flux de clientes que cumplen los criterios
     */
    public Flux<Cliente> ejecutar(CriteriosBusqueda criterios, Paginacion paginacion) {
        log.info("Ejecutando caso de uso: Busqueda avanzada con criterios: {}", criterios);

        return ClienteRepository.busquedaAvanzada(
                        criterios.getNombre(),
                        criterios.getApellido(),
                        criterios.getEdadMinima(),
                        criterios.getEdadMaxima(),
                        criterios.getCriterioOrdenamiento().getCampo(),
                        criterios.getDireccionOrdenamiento().getValor())
                .skip(paginacion.calcularOffset())
                .take(paginacion.getTamanio())
                .doOnComplete(() -> log.info("Busqueda avanzada completada"));
    }
    
    /**
     * Cuenta el total de resultados sin paginacion
     * 
     * @param criterios Criterios de busqueda
     * @return Mono con el total de resultados
     */
    public Mono<Long> contarResultados(CriteriosBusqueda criterios) {
        log.info("Ejecutando caso de uso: Contar resultados de busqueda");
        return ClienteRepository.contarBusquedaAvanzada(
                        criterios.getNombre(),
                        criterios.getApellido(),
                        criterios.getEdadMinima(),
                        criterios.getEdadMaxima())
                .doOnSuccess(count -> log.info("Total de resultados: {}", count));
    }
}

