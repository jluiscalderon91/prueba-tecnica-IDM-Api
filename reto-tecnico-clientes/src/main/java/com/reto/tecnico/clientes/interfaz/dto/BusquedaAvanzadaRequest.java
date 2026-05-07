package com.reto.tecnico.clientes.interfaz.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para encapsular los parámetros de busqueda avanzada
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusquedaAvanzadaRequest {
    
    private String nombre;
    private String apellido;
    private Integer edadMin;
    private Integer edadMax;
    
    @Builder.Default
    private Integer page = 0;
    
    @Builder.Default
    private Integer size = 10;
    
    @Builder.Default
    private String sortBy = "id";
    
    @Builder.Default
    private String sortDir = "asc";
}

