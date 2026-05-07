package com.reto.tecnico.clientes.interfaz.mapper;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.interfaz.dto.ClienteRequest;
import com.reto.tecnico.clientes.interfaz.dto.ClienteResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * Mapper para convertir entre DTOs y entidades de dominio usando MapStruct
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ClienteMapper {
    
    @Mapping(target = "id", ignore = true)
    Cliente toEntity(ClienteRequest request);
    
    ClienteResponse toResponse(Cliente cliente);
}

