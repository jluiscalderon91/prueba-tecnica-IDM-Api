package com.reto.tecnico.clientes.dominio.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * Enum que define los campos válidos para ordenar clientes
 */
@Getter
@RequiredArgsConstructor
public enum CriterioOrdenamiento {
    
    ID("id"),
    NOMBRE("nombre"),
    APELLIDO("apellido"),
    EDAD("edad");
    
    private final String campo;
    
    /**
     * Obtiene el criterio de ordenamiento desde un string, con un valor por defecto si no es válido
     */
    public static CriterioOrdenamiento from(String campo) {
        if (campo == null || campo.isBlank()) {
            return ID;
        }
        
        return Arrays.stream(values())
                .filter(criterio -> criterio.campo.equalsIgnoreCase(campo))
                .findFirst()
                .orElse(ID);
    }
}

