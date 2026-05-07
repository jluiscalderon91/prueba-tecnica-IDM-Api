package com.reto.tecnico.clientes.dominio.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Enum que define la direccion del ordenamiento
 */
@Getter
@RequiredArgsConstructor
public enum DireccionOrdenamiento {
    
    ASC("ASC"),
    DESC("DESC");
    
    private final String valor;
    
    /**
     * Obtiene la direccion de ordenamiento desde un string, por defecto ASC
     */
    public static DireccionOrdenamiento from(String direccion) {
        if (direccion == null || direccion.isBlank()) {
            return ASC;
        }
        
        return "desc".equalsIgnoreCase(direccion) ? DESC : ASC;
    }
}

