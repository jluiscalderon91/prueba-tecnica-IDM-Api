package com.reto.tecnico.clientes.dominio.exception;

/**
 * Excepcion lanzada cuando no se encuentra un cliente con el ID especificado
 */
public class ClienteNoEncontradoException extends RuntimeException {
    
    private static final String MESSAGE_TEMPLATE = "No se encontro cliente con el ID: %d";
    
    public ClienteNoEncontradoException(Long id) {
        super(String.format(MESSAGE_TEMPLATE, id));
    }
}

