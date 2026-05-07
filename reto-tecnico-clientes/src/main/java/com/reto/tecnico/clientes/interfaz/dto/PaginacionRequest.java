package com.reto.tecnico.clientes.interfaz.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para parámetros de paginacion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginacionRequest {
    
    @Builder.Default
    private int page = 0;
    
    @Builder.Default
    private int size = 10;
}

