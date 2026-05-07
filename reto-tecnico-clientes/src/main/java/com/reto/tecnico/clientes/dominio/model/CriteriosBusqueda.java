package com.reto.tecnico.clientes.dominio.model;

import lombok.Builder;
import lombok.Value;

/**
 * Value Object que encapsula los criterios de busqueda avanzada
 */
@Value
@Builder
public class CriteriosBusqueda {
    
    String nombre;
    String apellido;
    Integer edadMinima;
    Integer edadMaxima;
    CriterioOrdenamiento criterioOrdenamiento;
    DireccionOrdenamiento direccionOrdenamiento;
    
    /**
     * Verifica si hay algun filtro aplicado
     */
    public boolean tieneAlgunFiltro() {
        return tieneNombre() || tieneApellido() || tieneEdadMinima() || tieneEdadMaxima();
    }
    
    /**
     * Verifica si el filtro de nombre está presente y no vacío
     */
    public boolean tieneNombre() {
        return nombre != null && !nombre.trim().isEmpty();
    }
    
    /**
     * Verifica si el filtro de apellido está presente y no vacío
     */
    public boolean tieneApellido() {
        return apellido != null && !apellido.trim().isEmpty();
    }
    
    /**
     * Verifica si el filtro de edad mínima está presente
     */
    public boolean tieneEdadMinima() {
        return edadMinima != null;
    }
    
    /**
     * Verifica si el filtro de edad máxima está presente
     */
    public boolean tieneEdadMaxima() {
        return edadMaxima != null;
    }
    
    /**
     * Obtiene el nombre en minusculas para busqueda case-insensitive
     */
    public String getNombreLowerCase() {
        return nombre != null ? nombre.toLowerCase() : null;
    }
    
    /**
     * Obtiene el apellido en minusculas para busqueda case-insensitive
     */
    public String getApellidoLowerCase() {
        return apellido != null ? apellido.toLowerCase() : null;
    }
}

