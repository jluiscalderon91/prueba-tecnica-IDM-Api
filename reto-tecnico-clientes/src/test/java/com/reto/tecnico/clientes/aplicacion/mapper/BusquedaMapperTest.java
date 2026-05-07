package com.reto.tecnico.clientes.aplicacion.mapper;

import com.reto.tecnico.clientes.dominio.model.CriteriosBusqueda;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
import com.reto.tecnico.clientes.interfaz.dto.BusquedaAvanzadaRequest;
import com.reto.tecnico.clientes.interfaz.dto.PaginacionRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

class BusquedaMapperTest {

    private BusquedaMapper busquedaMapper;

    @BeforeEach
    void setUp() {
        busquedaMapper = new BusquedaMapper();
    }

    @Test
    void cuandoMapearBusquedaAvanzadaRequest_conDatosBasicos_deberiaCrearCriteriosBusqueda() {
        BusquedaAvanzadaRequest request = BusquedaAvanzadaRequest.builder()
                .nombre("Juan")
                .apellido("Pérez")
                .edadMin(25)
                .edadMax(45)
                .build();

        CriteriosBusqueda criterios = busquedaMapper.toCriteriosBusqueda(request);

        assertNotNull(criterios);
        assertEquals("Juan", criterios.getNombre());
        assertEquals("Pérez", criterios.getApellido());
        assertEquals(25, criterios.getEdadMinima());
        assertEquals(45, criterios.getEdadMaxima());
    }

    @Test
    void cuandoMapearBusquedaAvanzadaRequest_conSoloNombre_deberiaMapearCorrectamente() {
        BusquedaAvanzadaRequest request = BusquedaAvanzadaRequest.builder()
                .nombre("María")
                .build();

        CriteriosBusqueda criterios = busquedaMapper.toCriteriosBusqueda(request);

        assertEquals("María", criterios.getNombre());
        assertNull(criterios.getApellido());
    }

    @Test
    void cuandoMapearBusquedaAvanzadaRequest_conSoloEdades_deberiaMapearRangoEdades() {
        BusquedaAvanzadaRequest request = BusquedaAvanzadaRequest.builder()
                .edadMin(18)
                .edadMax(65)
                .build();

        CriteriosBusqueda criterios = busquedaMapper.toCriteriosBusqueda(request);

        assertEquals(18, criterios.getEdadMinima());
        assertEquals(65, criterios.getEdadMaxima());
    }

    @Test
    void cuandoMapearPaginacionDesdeBusqueda_conPaginaYTamaño_deberiaCrearPaginacion() {
        BusquedaAvanzadaRequest request = BusquedaAvanzadaRequest.builder()
                .page(1)
                .size(10)
                .build();

        Paginacion paginacion = busquedaMapper.toPaginacion(request);

        assertNotNull(paginacion);
        assertEquals(1, paginacion.getPagina());
        assertEquals(10, paginacion.getTamanio());
    }

    @Test
    void cuandoMapearPaginacionDesdePaginacionRequest_conPaginaYTamaño_deberiaCrearPaginacion() {
        PaginacionRequest request = PaginacionRequest.builder()
                .page(2)
                .size(20)
                .build();

        Paginacion paginacion = busquedaMapper.toPaginacion(request);

        assertNotNull(paginacion);
        assertEquals(2, paginacion.getPagina());
        assertEquals(20, paginacion.getTamanio());
    }

    @Test
    void cuandoMapearPaginacion_conPagina0_deberiaMapearCorrectamente() {
        PaginacionRequest request = PaginacionRequest.builder()
                .page(0)
                .size(5)
                .build();

        Paginacion paginacion = busquedaMapper.toPaginacion(request);

        assertEquals(0, paginacion.getPagina());
        assertEquals(5, paginacion.getTamanio());
    }

    @Test
    void cuandoMapearBusquedaAvanzada_conValoresDefault_deberiaUsarDefaults() {
        BusquedaAvanzadaRequest request = BusquedaAvanzadaRequest.builder()
                .nombre("Test")
                .build();

        Paginacion paginacion = busquedaMapper.toPaginacion(request);

        assertEquals(0, paginacion.getPagina());
        assertEquals(10, paginacion.getTamanio());
    }

    @Test
    void cuandoMapearBusquedaAvanzada_conMultiplesCampos_deberiaMapearTodos() {
        BusquedaAvanzadaRequest request = BusquedaAvanzadaRequest.builder()
                .nombre("Carlos")
                .apellido("López")
                .edadMin(30)
                .edadMax(50)
                .page(1)
                .size(15)
                .build();

        CriteriosBusqueda criterios = busquedaMapper.toCriteriosBusqueda(request);
        Paginacion paginacion = busquedaMapper.toPaginacion(request);

        assertEquals("Carlos", criterios.getNombre());
        assertEquals(1, paginacion.getPagina());
    }
}
