package com.reto.tecnico.clientes.dominio.model;

import lombok.Builder;
import lombok.Value;

/**
 * Value Object para manejar parámetros de paginacion
 */
@Value
@Builder
public class Paginacion {
    
    public static final int PAGINA_DEFAULT = 0;
    public static final int TAMANIO_DEFAULT = 10;
    public static final int TAMANIO_MINIMO = 1;
    public static final int TAMANIO_MAXIMO = 100;
    
    int pagina;
    int tamanio;
    
    /**
     * Crea una instancia de paginacion validando los parámetros
     */
    public static Paginacion of(int pagina, int tamanio) {
        int paginaValidada = Math.max(0, pagina);
        int tamanioValidado = Math.max(TAMANIO_MINIMO, Math.min(tamanio, TAMANIO_MAXIMO));
        
        return Paginacion.builder()
                .pagina(paginaValidada)
                .tamanio(tamanioValidado)
                .build();
    }
    
    /**
     * Calcula el offset para consultas SQL
     */
    public long calcularOffset() {
        return (long) pagina * tamanio;
    }
}

