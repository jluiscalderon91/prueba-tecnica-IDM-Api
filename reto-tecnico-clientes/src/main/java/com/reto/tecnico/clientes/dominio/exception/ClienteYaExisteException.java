package com.reto.tecnico.clientes.dominio.exception;

/**
 * Excepcion lanzada cuando se intenta guardar un cliente con un ID duplicado
 */
public class ClienteYaExisteException extends RuntimeException {
    
    public ClienteYaExisteException(Long id) {
        super("Ya existe un cliente con el ID: " + id);
    }
}

