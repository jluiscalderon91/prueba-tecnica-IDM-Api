package com.reto.tecnico.clientes.interfaz.dto;

import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para devolver la informacion de un cliente
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponse {
    
    private Long id;
    private String nombre;
    private String apellido;
    private EstadoCliente estado;
    private Integer edad;
}

