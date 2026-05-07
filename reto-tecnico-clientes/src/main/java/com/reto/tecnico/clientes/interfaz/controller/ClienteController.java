package com.reto.tecnico.clientes.interfaz.controller;

import com.reto.tecnico.clientes.aplicacion.service.ClienteService;
import com.reto.tecnico.clientes.interfaz.dto.ClienteRequest;
import com.reto.tecnico.clientes.interfaz.dto.ClienteResponse;
import com.reto.tecnico.clientes.interfaz.dto.BusquedaAvanzadaRequest;
import com.reto.tecnico.clientes.interfaz.dto.PagedResponse;
import com.reto.tecnico.clientes.interfaz.dto.PaginacionRequest;
import com.reto.tecnico.clientes.interfaz.mapper.ClienteMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Controlador REST reactivo para operaciones de Cliente
 */
@Tag(name = "Clientes", description = "API para gestion de clientes")
@Slf4j
@RestController
@RequestMapping("/api/clientes")
@RequiredArgsConstructor
public class ClienteController {
    
    private final ClienteService ClienteService;
    private final ClienteMapper ClienteMapper;
    
    /**
     * Endpoint para grabar un cliente
     * 
     * @param request Datos del Cliente a grabar
     * @return Mono con el Cliente creado (incluyendo ID autogenerado) con status 201 CREATED
     */
    @Operation(summary = "Crear nuevo cliente", description = "Crea un nuevo Cliente en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Cliente creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "409", description = "El Cliente ya existe")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ClienteResponse> GuardarCliente(
            @Parameter(description = "Datos del Cliente a crear", required = true)
            @Valid @RequestBody ClienteRequest request) {
        log.info("Recibida petición para guardar cliente: {}", request);
        return ClienteService.guardarCliente(ClienteMapper.toEntity(request))
                .map(ClienteMapper::toResponse);
    }
    
    /**
     * Endpoint para obtener todos los clientes con estado activo
     * 
     * @return Flux de clientes activos
     */
    @Operation(summary = "Obtener clientes activos", description = "Retorna todos los clientes con estado ACTIVO")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de clientes activos obtenida exitosamente")
    })
    @GetMapping("/activos")
    public Flux<ClienteResponse> ObtenerClientesActivos() {
        log.info("Recibida peticion para obtener clientes activos");
        return ClienteService.obtenerClientesActivos()
                .map(ClienteMapper::toResponse);
    }
    
    /**
     * Endpoint para obtener clientes activos con paginacion
     * 
     * @param request DTO con parámetros de paginacion
     * @return Flux de clientes activos paginados
     */
    @Operation(summary = "Obtener clientes activos paginados", description = "Retorna clientes activos con paginacion")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Página de clientes activos obtenida exitosamente")
    })
    @GetMapping("/activos/paginated")
    public Flux<ClienteResponse> ObtenerClientesActivosPaginados(
            @Parameter(description = "Parámetros de paginacion (page, size)") PaginacionRequest request) {
        log.info("Recibida peticion para obtener clientes activos paginados - Request: {}", request);
        return ClienteService.obtenerClientesActivosPaginados(request)
                .map(ClienteMapper::toResponse);
    }
    
    /**
     * Endpoint para contar clientes activos
     * 
     * @return Mono con el total de clientes activos
     */
    @Operation(summary = "Contar clientes activos", description = "Retorna el numero total de clientes con estado ACTIVO")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    @GetMapping("/activos/count")
    public Mono<Long> contarClientesActivos() {
        log.info("Recibida peticion para contar clientes activos");
        return ClienteService.contarClientesActivos();
    }
    
    /**
     * Endpoint para busqueda avanzada con filtros multiples, paginacion y ordenamiento
     * 
     * @param request DTO con todos los parámetros de busqueda
     * @return Flux de clientes filtrados y ordenados
     */
    @Operation(summary = "Busqueda avanzada de clientes", 
               description = "Busqueda con filtros multiples (nombre, apellido, estado, edad), paginacion y ordenamiento")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Busqueda ejecutada exitosamente")
    })
    @GetMapping("/search")
    public Flux<ClienteResponse> busquedaAvanzada(
            @Parameter(description = "Criterios de busqueda: nombre, apellido, estado, edadMin, edadMax, page, size, sortBy, direction") 
            BusquedaAvanzadaRequest request) {
        log.info("Busqueda avanzada - Request: {}", request);
        return ClienteService.busquedaAvanzada(request)
                .map(ClienteMapper::toResponse);
    }
    
    /**
     * Endpoint para busqueda avanzada con metadata de paginacion
     * 
     * @param request DTO con todos los parámetros de busqueda
     * @return Mono con respuesta paginada que incluye datos y metadata
     */
    @Operation(summary = "Busqueda avanzada paginada", 
               description = "Busqueda con filtros y metadata de paginacion (totalElements, totalPages, hasNext, hasPrevious)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Busqueda ejecutada exitosamente con metadata de paginacion")
    })
    @GetMapping("/search/paged")
    public Mono<PagedResponse<ClienteResponse>> busquedaAvanzadaPaginada(
            @Parameter(description = "Criterios de busqueda con paginacion") 
            BusquedaAvanzadaRequest request) {
        log.info("Busqueda avanzada paginada - Request: {}", request);
        
        // Obtener datos y conteo en paralelo
        Mono<List<ClienteResponse>> dataMono = ClienteService.busquedaAvanzada(request)
                .map(ClienteMapper::toResponse)
                .collectList();
        
        Mono<Long> countMono = ClienteService.contarBusquedaAvanzada(request);
        
        return Mono.zip(dataMono, countMono)
                .map(tuple -> construirRespuestaPaginada(tuple.getT1(), tuple.getT2(), request));
    }
    
    /**
     * Endpoint para contar resultados de busqueda avanzada
     * 
     * @param request DTO con los parámetros de busqueda
     * @return Mono con el total de clientes que coinciden con los filtros
     */
    @Operation(summary = "Contar resultados de busqueda", 
               description = "Retorna el numero total de clientes que coinciden con los criterios de busqueda")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Conteo obtenido exitosamente")
    })
    @GetMapping("/search/count")
    public Mono<Long> contarBusquedaAvanzada(
            @Parameter(description = "Criterios de busqueda para el conteo") 
            BusquedaAvanzadaRequest request) {
        log.info("Contando resultados busqueda - Request: {}", request);
        return ClienteService.contarBusquedaAvanzada(request);
    }
    
    /**
     * Endpoint para obtener el proximo ID disponible
     * 
     * @return Mono con el proximo ID a generar
     */
    @Operation(summary = "Obtener proximo ID disponible", 
               description = "Retorna el siguiente ID disponible para la creacion de un nuevo cliente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Proximo ID obtenido exitosamente")
    })
    @GetMapping("/proximo-id")
    public Mono<Long> obtenerProximoId() {
        log.info("Recibida peticion para obtener proximo ID");
        return ClienteService.obtenerProximoId();
    }
    
    /**
     * Endpoint para actualizar un cliente
     * 
     * @param id ID del Cliente a actualizar
     * @param request Datos actualizados del cliente
     * @return Mono con el Cliente actualizado
     */
    @Operation(summary = "Actualizar cliente",
               description = "Actualiza los datos de un Cliente existente. Usa transacciones reactivas para garantizar atomicidad")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Cliente actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @PutMapping("/{id}")
    public Mono<ClienteResponse> ActualizarCliente(
            @Parameter(description = "ID del Cliente a actualizar", required = true) @PathVariable Long id, 
            @Parameter(description = "Datos actualizados del cliente", required = true) @Valid @RequestBody ClienteRequest request) {
        log.info("Recibida peticion para actualizar Cliente con ID: {}", id);
        return ClienteService.actualizarCliente(id, ClienteMapper.toEntity(request))
                .map(ClienteMapper::toResponse);
    }
    
    /**
     * Endpoint para eliminar logicamente un Cliente (cambiar estado a INACTIVO)
     * 
     * @param id ID del Cliente a eliminar
     * @return Mono vacío con status 204 NO CONTENT
     */
    @Operation(summary = "Eliminar Cliente (soft delete)", 
               description = "Elimina logicamente un Cliente cambiando su estado a INACTIVO. No se elimina físicamente de la base de datos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Cliente eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Cliente no encontrado")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> EliminarCliente(
            @Parameter(description = "ID del Cliente a eliminar", required = true) @PathVariable Long id) {
        log.info("Recibida peticion para eliminar Cliente con ID: {}", id);
        return ClienteService.eliminarCliente(id);
    }
    
    /**
     * Construye la respuesta paginada con metadata
     * MÃ©todo auxiliar del controlador para construccion de respuesta HTTP
     */
    private PagedResponse<ClienteResponse> construirRespuestaPaginada(
            List<ClienteResponse> data, 
            long totalElements, 
            BusquedaAvanzadaRequest request) {
        
        int pageSize = request.getSize();
        int currentPage = request.getPage();
        long totalPages = PagedResponse.calcularTotalPaginas(totalElements, pageSize);
        
        return PagedResponse.<ClienteResponse>builder()
                .data(data)
                .totalElements(totalElements)
                .currentPage(currentPage)
                .pageSize(pageSize)
                .totalPages(totalPages)
                .hasNext(currentPage < totalPages - 1)
                .hasPrevious(currentPage > 0)
                .build();
    }
}

