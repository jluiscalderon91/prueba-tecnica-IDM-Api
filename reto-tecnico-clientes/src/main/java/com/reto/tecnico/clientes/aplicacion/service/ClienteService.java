package com.reto.tecnico.clientes.aplicacion.service;

import com.reto.tecnico.clientes.aplicacion.mapper.BusquedaMapper;
import com.reto.tecnico.clientes.aplicacion.usecase.*;
import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.CriteriosBusqueda;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
import com.reto.tecnico.clientes.interfaz.dto.BusquedaAvanzadaRequest;
import com.reto.tecnico.clientes.interfaz.dto.PaginacionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Servicio de aplicacion que orquesta los casos de uso
 * Responsabilidad:
 * - Coordinar multiples casos de uso si es necesario
 * - Convertir DTOs de interfaz a objetos de dominio
 * - Aplicar logica de aplicacion transversal
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteService {
    
    // Casos de uso inyectados
    private final GuardarClienteUseCase GuardarClienteUseCase;
    private final ObtenerClientesActivosUseCase ObtenerClientesActivosUseCase;
    private final ObtenerClientesActivosPaginadosUseCase ObtenerClientesActivosPaginadosUseCase;
    private final ActualizarClienteUseCase ActualizarClienteUseCase;
    private final EliminarClienteLogicoUseCase EliminarClienteLogicoUseCase;
    private final BuscarClientesAvanzadaUseCase BuscarClientesAvanzadaUseCase;
    private final ObtenerProximoIdUseCase obtenerProximoIdUseCase;
    
    // Mapper para conversion de DTOs a dominio
    private final BusquedaMapper busquedaMapper;
    
    /**
     * Guarda un nuevo cliente
     */
    public Mono<Cliente> guardarCliente(Cliente cliente) {
        return GuardarClienteUseCase.ejecutar(cliente);
    }
    
    /**
     * Lista todos los clientes por estado
     */
    public Flux<Cliente> listarClientesPorEstado(EstadoCliente estado) {
        log.info("Listando clientes con estado: {}", estado);
        return ObtenerClientesActivosUseCase.ejecutar();
    }
    
    /**
     * Obtiene todos los clientes activos
     */
    public Flux<Cliente> obtenerClientesActivos() {
        return ObtenerClientesActivosUseCase.ejecutar();
    }
    
    /**
     * Obtiene clientes activos con paginacion
     * Convierte DTO a objeto de dominio
     */
    public Flux<Cliente> obtenerClientesActivosPaginados(PaginacionRequest request) {
        Paginacion paginacion = busquedaMapper.toPaginacion(request);
        return ObtenerClientesActivosPaginadosUseCase.ejecutar(paginacion);
    }
    
    /**
     * Cuenta el total de clientes activos
     */
    public Mono<Long> contarClientesActivos() {
        return ObtenerClientesActivosPaginadosUseCase.contarTotal();
    }
    
    /**
     * Busqueda avanzada con filtros
     * Convierte el DTO a objetos de dominio y ejecuta el caso de uso
     */
    public Flux<Cliente> busquedaAvanzada(BusquedaAvanzadaRequest request) {
        CriteriosBusqueda criterios = busquedaMapper.toCriteriosBusqueda(request);
        Paginacion paginacion = busquedaMapper.toPaginacion(request);
        return BuscarClientesAvanzadaUseCase.ejecutar(criterios, paginacion);
    }
    
    /**
     * Cuenta resultados de busqueda avanzada
     * Convierte el DTO a objetos de dominio
     */
    public Mono<Long> contarBusquedaAvanzada(BusquedaAvanzadaRequest request) {
        CriteriosBusqueda criterios = busquedaMapper.toCriteriosBusqueda(request);
        return BuscarClientesAvanzadaUseCase.contarResultados(criterios);
    }
    
    /**
     * Obtiene el proximo ID disponible
     */
    public Mono<Long> obtenerProximoId() {
        return obtenerProximoIdUseCase.ejecutar();
    }
    
    /**
     * Actualiza un Cliente existente
     */
    public Mono<Cliente> actualizarCliente(Long id, Cliente cliente) {
        return ActualizarClienteUseCase.ejecutar(id, cliente);
    }
    
    /**
     * Elimina logicamente un cliente
     */
    public Mono<Void> eliminarCliente(Long id) {
        return EliminarClienteLogicoUseCase.ejecutar(id);
    }
}

