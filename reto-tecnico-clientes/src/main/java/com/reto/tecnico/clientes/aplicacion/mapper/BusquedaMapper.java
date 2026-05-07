package com.reto.tecnico.clientes.aplicacion.mapper;

import com.reto.tecnico.clientes.dominio.model.CriterioOrdenamiento;
import com.reto.tecnico.clientes.dominio.model.CriteriosBusqueda;
import com.reto.tecnico.clientes.dominio.model.DireccionOrdenamiento;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
import com.reto.tecnico.clientes.interfaz.dto.BusquedaAvanzadaRequest;
import com.reto.tecnico.clientes.interfaz.dto.PaginacionRequest;
import org.springframework.stereotype.Component;

/**
 * Mapper de la capa de aplicacion
 * Responsabilidad: Convertir DTOs de interfaz a objetos de dominio
 */
@Component
public class BusquedaMapper {
    
    /**
     * Convierte un BusquedaAvanzadaRequest a CriteriosBusqueda
     * 
     * @param request DTO de request
     * @return CriteriosBusqueda del dominio
     */
    public CriteriosBusqueda toCriteriosBusqueda(BusquedaAvanzadaRequest request) {
        return CriteriosBusqueda.builder()
                .nombre(request.getNombre())
                .apellido(request.getApellido())
                .edadMinima(request.getEdadMin())
                .edadMaxima(request.getEdadMax())
                .criterioOrdenamiento(CriterioOrdenamiento.from(request.getSortBy()))
                .direccionOrdenamiento(DireccionOrdenamiento.from(request.getSortDir()))
                .build();
    }
    
    /**
     * Crea un objeto Paginacion desde el request
     * 
     * @param request DTO de request
     * @return Paginacion del dominio
     */
    public Paginacion toPaginacion(BusquedaAvanzadaRequest request) {
        return Paginacion.of(request.getPage(), request.getSize());
    }
    
    /**
     * Convierte un PaginacionRequest a Paginacion del dominio
     * 
     * @param request DTO de paginacion
     * @return Paginacion del dominio
     */
    public Paginacion toPaginacion(PaginacionRequest request) {
        return Paginacion.of(request.getPage(), request.getSize());
    }
}

