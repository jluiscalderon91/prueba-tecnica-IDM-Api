package com.reto.tecnico.clientes.dominio.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClienteTest {

    @Test
    void cuandoIsNew_conIdNulo_deberiaRetornarTrue() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .edad(30)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        boolean isNew = cliente.isNew();

        // Assert
        assertTrue(isNew);
    }

    @Test
    void cuandoIsNew_conIdPresente_deberiaRetornarFalse() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .edad(30)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        boolean isNew = cliente.isNew();

        // Assert
        assertFalse(isNew);
    }

    @Test
    void cuandoGetId_conIdAsignado_deberiaRetornarId() {
        // Arrange
        long expectedId = 5L;
        Cliente cliente = Cliente.builder()
                .id(expectedId)
                .nombre("María")
                .apellido("García")
                .edad(28)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        Long actualId = cliente.getId();

        // Assert
        assertEquals(expectedId, actualId);
    }

    @Test
    void cuandoGetId_conIdNulo_deberiaRetornarNulo() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .nombre("Carlos")
                .apellido("López")
                .edad(35)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act
        Long id = cliente.getId();

        // Assert
        assertNull(id);
    }

    @Test
    void cuandoCrearCliente_conTodosLosCampos_deberiaGuardarCorrectamente() {
        // Arrange & Act
        Cliente cliente = Cliente.builder()
                .id(1L)
                .nombre("Ana")
                .apellido("Martínez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Assert
        assertNotNull(cliente);
        assertEquals(1L, cliente.getId());
        assertEquals("Ana", cliente.getNombre());
        assertEquals("Martínez", cliente.getApellido());;
        assertEquals(25, cliente.getEdad());
        assertEquals(EstadoCliente.ACTIVO, cliente.getEstado());
    }

    @Test
    void cuandoCrearCliente_conEstadoInactivo_deberiaGuardarEstadoCorrectamente() {
        // Arrange & Act
        Cliente cliente = Cliente.builder()
                .id(2L)
                .nombre("Jorge")
                .apellido("Ramírez")
                .edad(40)
                .estado(EstadoCliente.INACTIVO)
                .build();

        // Assert
        assertEquals(EstadoCliente.INACTIVO, cliente.getEstado());
    }

    @Test
    void cuandoIsNew_conDiferentesIds_deberiaEvaluarCorrectamente() {
        // Arrange & Act
        Cliente clienteNuevo = Cliente.builder().nombre("Test").build();
        Cliente clienteExistente1 = Cliente.builder().id(0L).nombre("Test").build();
        Cliente clienteExistente2 = Cliente.builder().id(100L).nombre("Test").build();

        // Assert
        assertTrue(clienteNuevo.isNew());
        assertFalse(clienteExistente1.isNew());
        assertFalse(clienteExistente2.isNew());
    }

    @Test
    void cuandoObtenerDatosCliente_deberiaRetornarTodosLosValores() {
        // Arrange
        Cliente cliente = Cliente.builder()
                .id(10L)
                .nombre("Roberto")
                .apellido("Gómez")
                .edad(50)
                .estado(EstadoCliente.ACTIVO)
                .build();

        // Act & Assert
        assertAll(
                () -> assertEquals(10L, cliente.getId()),
                () -> assertEquals("Roberto", cliente.getNombre()),
                () -> assertEquals("Gómez", cliente.getApellido()),
                () -> assertEquals(50, cliente.getEdad()),
                () -> assertEquals(EstadoCliente.ACTIVO, cliente.getEstado()),
                () -> assertFalse(cliente.isNew())
        );
    }
}
