package com.reto.tecnico.clientes.interfaz.mapper;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.interfaz.dto.ClienteRequest;
import com.reto.tecnico.clientes.interfaz.dto.ClienteResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class ClienteMapperTest {

    private ClienteMapper clienteMapper;

    @BeforeEach
    void setUp() {
        clienteMapper = new ClienteMapperImpl();
    }

    @Test
    void cuandoConvertirRequestAEntity_conDatosValidos_debeCrearClienteCorrectamente() {
        // Arrange
        ClienteRequest request = ClienteRequest.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .edad(30)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        Cliente cliente = clienteMapper.toEntity(request);

        // Assert
        assertNotNull(cliente);
        assertEquals("Juan", cliente.getNombre());
        assertEquals("Pérez", cliente.getApellido());
        assertEquals(30, cliente.getEdad());
        assertEquals(EstadoCliente.ACTIVO, cliente.getEstado());
    }

    @Test
    void cuandoConvertirEntityAResponse_conClienteActivo_debeMapearCorrectamente() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .id(1L)
                .nombre("María")
                .apellido("García")
                .edad(28)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        ClienteResponse response = clienteMapper.toResponse(cliente);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("María", response.getNombre());
        assertEquals("García", response.getApellido());
        assertEquals(28, response.getEdad());
        assertEquals(EstadoCliente.ACTIVO, response.getEstado());
    }

    @Test
    void cuandoConvertirEntityAResponse_conClienteInactivo_debeMapearEstadoCorrectamente() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .id(2L)
                .nombre("Carlos")
                .apellido("López")
                .edad(35)
                .estado(EstadoCliente.INACTIVO)
                .build();

        // Act
        ClienteResponse response = clienteMapper.toResponse(cliente);

        // Assert
        assertNotNull(response);
        assertEquals(EstadoCliente.INACTIVO, response.getEstado());
        assertEquals(2L, response.getId());
    }

    @Test
    void cuandoConvertirEntityAResponse_conClienteNuevo_debeMapearIdNulo() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .nombre("Ana")
                .apellido("Martínez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        ClienteResponse response = clienteMapper.toResponse(cliente);

        // Assert
        assertNotNull(response);
        assertNull(response.getId());
        assertEquals("Ana", response.getNombre());
    }

    @Test
    void cuandoConvertirRequestAEntity_conTodosCampos_debeMapearCompleto() {
        // Arrange
        ClienteRequest request = ClienteRequest.builder()
                .nombre("Pedro")
                .apellido("González")
                .edad(45)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        Cliente cliente = clienteMapper.toEntity(request);

        // Assert
        assertEquals("Pedro", cliente.getNombre());
        assertEquals("González", cliente.getApellido());
        assertEquals(45, cliente.getEdad());
        assertEquals(EstadoCliente.ACTIVO, cliente.getEstado());
    }

    @Test
    void cuandoConvertirEntityAResponse_conEstadoActivo_debeMapearEstadoCorrectamente() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .id(5L)
                .nombre("Rosa")
                .apellido("Fernández")
                .edad(32)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        ClienteResponse response = clienteMapper.toResponse(cliente);

        // Assert
        assertEquals(EstadoCliente.ACTIVO, response.getEstado());
        assertEquals("Rosa", response.getNombre());
    }

    @Test
    void cuandoConvertirRequestAEntity_conEdadMinima_debeMapearCorrectamente() {
        // Arrange
        ClienteRequest request = ClienteRequest.builder()
                .nombre("Luis")
                .apellido("Jiménez")
                .edad(1)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        Cliente cliente = clienteMapper.toEntity(request);

        // Assert
        assertEquals(1, cliente.getEdad());
    }

    @Test
    void cuandoConvertirRequestAEntity_multipleRequests_debeMapearCadaUnoCorrectamente() {
        // Arrange
        ClienteRequest req1 = ClienteRequest.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .edad(30)
                .estado(EstadoCliente.ACTIVO)
                .build();
        
        ClienteRequest req2 = ClienteRequest.builder()
                .nombre("María")
                .apellido("García")
                .edad(25)
                .estado(EstadoCliente.INACTIVO)
                .build();

        // Act
        Cliente cliente1 = clienteMapper.toEntity(req1);
        Cliente cliente2 = clienteMapper.toEntity(req2);

        // Assert
        assertEquals("Juan", cliente1.getNombre());
        assertEquals("María", cliente2.getNombre());
        assertEquals(30, cliente1.getEdad());
        assertEquals(25, cliente2.getEdad());
    }
}
