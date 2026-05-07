package com.reto.tecnico.clientes.dominio.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CriteriosBusquedaTest {

    @Test
    void cuandoTieneAlgunFiltro_conTodos_deberiaRetornarTrue() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .edadMinima(25)
                .edadMaxima(45)
                .build();

        boolean tiene = criterios.tieneAlgunFiltro();
        assertTrue(tiene);
    }

    @Test
    void cuandoTieneNombre_conNombrePresente_deberiaRetornarTrue() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .nombre("Carlos")
                .build();

        boolean tiene = criterios.tieneNombre();
        assertTrue(tiene);
    }

    @Test
    void cuandoTieneNombre_sinNombre_deberiaRetornarFalse() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder().build();
        assertFalse(criterios.tieneNombre());
    }

    @Test
    void cuandoGetNombreLowerCase_conNombre_deberiaRetornarEnMinusculas() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .nombre("JUAN MANUEL")
                .build();

        String nombreLower = criterios.getNombreLowerCase();
        assertEquals("juan manuel", nombreLower);
    }

    @Test
    void cuandoGetNombreLowerCase_sinNombre_deberiaRetornarNulo() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder().build();
        assertNull(criterios.getNombreLowerCase());
    }

    @Test
    void cuandoTieneEdadMinima_conEdadMin_deberiaRetornarTrue() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .edadMinima(20)
                .build();

        assertTrue(criterios.tieneEdadMinima());
    }

    @Test
    void cuandoTieneEdadMaxima_conEdadMax_deberiaRetornarTrue() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .edadMaxima(60)
                .build();

        assertTrue(criterios.tieneEdadMaxima());
    }

    @Test
    void cuandoGetApellidoLowerCase_conApellido_deberiaRetornarEnMinusculas() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .apellido("PÉREZ MORALES")
                .build();

        String apellidoLower = criterios.getApellidoLowerCase();
        assertEquals("pérez morales", apellidoLower);
    }

    @Test
    void cuandoTieneAlgunFiltro_conSoloNombre_deberiaRetornarTrue() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder()
                .nombre("María")
                .build();

        assertTrue(criterios.tieneAlgunFiltro());
    }

    @Test
    void cuandoTieneAlgunFiltro_conNinguno_deberiaRetornarFalse() {
        CriteriosBusqueda criterios = CriteriosBusqueda.builder().build();
        assertFalse(criterios.tieneAlgunFiltro());
    }
}
