package com.reto.tecnico.clientes.interfaz.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Respuesta paginada con metadata
 * @param <T> Tipo de datos contenidos
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagedResponse<T> {
    
    private List<T> data;
    private long totalElements;
    private int currentPage;
    private int pageSize;
    private long totalPages;
    private boolean hasNext;
    private boolean hasPrevious;
    
    /**
     * Calcula el total de páginas
     */
    public static long calcularTotalPaginas(long totalElements, int pageSize) {
        return (totalElements + pageSize - 1) / pageSize;
    }
}

