package com.reto.tecnico.clientes.dominio.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaginacionTest {

    @Test
    void cuandoCrearPaginacion_conPageYSize_deberiaCrearCorrectamente() {
        // Act
        Paginacion paginacion = Paginacion.of(1, 10);

        // Assert
        assertNotNull(paginacion);
        assertEquals(1, paginacion.getPagina());
        assertEquals(10, paginacion.getTamanio());
    }

    @Test
    void cuandoCalcularOffset_conPage0YSize10_deberiaRetornar0() {
        // Arrange
        Paginacion paginacion = Paginacion.of(0, 10);

        // Act
        long offset = paginacion.calcularOffset();

        // Assert
        assertEquals(0, offset);
    }

    @Test
    void cuandoCalcularOffset_conPage1YSize10_deberiaRetornar10() {
        // Arrange
        Paginacion paginacion = Paginacion.of(1, 10);

        // Act
        long offset = paginacion.calcularOffset();

        // Assert
        assertEquals(10, offset);
    }

    @Test
    void cuandoCalcularOffset_conPage2YSize20_deberiaRetornar40() {
        // Arrange
        Paginacion paginacion = Paginacion.of(2, 20);

        // Act
        long offset = paginacion.calcularOffset();

        // Assert
        assertEquals(40, offset);
    }

    @Test
    void cuandoCrearPaginacion_conDiferenteTamaño_deberiaCalcularOffsetsCorrectamente() {
        // Arrange
        Paginacion paginacion1 = Paginacion.of(0, 5);
        Paginacion paginacion2 = Paginacion.of(1, 5);
        Paginacion paginacion3 = Paginacion.of(2, 5);

        // Act & Assert
        assertEquals(0, paginacion1.calcularOffset());
        assertEquals(5, paginacion2.calcularOffset());
        assertEquals(10, paginacion3.calcularOffset());
    }

    @Test
    void cuandoObtenerPage_deberiaRetornarPageCorrecto() {
        // Arrange
        Paginacion paginacion = Paginacion.of(3, 25);

        // Act
        int page = paginacion.getPagina();

        // Assert
        assertEquals(3, page);
    }

    @Test
    void cuandoObtenerSize_deberiaRetornarSizeCorrecto() {
        // Arrange
        Paginacion paginacion = Paginacion.of(5, 50);

        // Act
        int size = paginacion.getTamanio();

        // Assert
        assertEquals(50, size);
    }

    @Test
    void cuandoCrearMultiplesPaginaciones_conDiferentesValores_deberiaFuncionarIndependientemente() {
        // Arrange & Act
        Paginacion p1 = Paginacion.of(0, 10);
        Paginacion p2 = Paginacion.of(1, 20);
        Paginacion p3 = Paginacion.of(2, 15);

        // Assert
        assertEquals(0, p1.calcularOffset());
        assertEquals(20, p2.calcularOffset());
        assertEquals(30, p3.calcularOffset());
    }
}
