package com.reto.tecnico.clientes.aplicacion.service;

import com.reto.tecnico.clientes.aplicacion.mapper.BusquedaMapper;
import com.reto.tecnico.clientes.aplicacion.usecase.*;
import com.reto.tecnico.clientes.dominio.model.*;
import com.reto.tecnico.clientes.interfaz.dto.BusquedaAvanzadaRequest;
import com.reto.tecnico.clientes.interfaz.dto.PaginacionRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private GuardarClienteUseCase guardarClienteUseCase;

    @Mock
    private ObtenerClientesActivosUseCase obtenerClientesActivosUseCase;

    @Mock
    private ObtenerClientesActivosPaginadosUseCase obtenerClientesActivosPaginadosUseCase;

    @Mock
    private ActualizarClienteUseCase actualizarClienteUseCase;

    @Mock
    private EliminarClienteLogicoUseCase eliminarClienteLogicoUseCase;

    @Mock
    private BuscarClientesAvanzadaUseCase buscarClientesAvanzadaUseCase;

    @Mock
    private ObtenerProximoIdUseCase obtenerProximoIdUseCase;

    @Mock
    private BusquedaMapper busquedaMapper;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void deberiaGuardarCliente() {

        Cliente cliente = Cliente.builder().id(1L).build();

        when(guardarClienteUseCase.ejecutar(cliente))
                .thenReturn(Mono.just(cliente));

        StepVerifier.create(clienteService.guardarCliente(cliente))
                .expectNext(cliente)
                .verifyComplete();

        verify(guardarClienteUseCase).ejecutar(cliente);
    }

    @Test
    void deberiaListarClientesActivos() {

        Cliente c1 = Cliente.builder().id(1L).build();

        when(obtenerClientesActivosUseCase.ejecutar())
                .thenReturn(Flux.just(c1));

        StepVerifier.create(clienteService.obtenerClientesActivos())
                .expectNext(c1)
                .verifyComplete();

        verify(obtenerClientesActivosUseCase).ejecutar();
    }

    @Test
    void deberiaListarClientesPorEstado() {

        Cliente c1 = Cliente.builder().id(1L).build();

        when(obtenerClientesActivosUseCase.ejecutar())
                .thenReturn(Flux.just(c1));

        StepVerifier.create(
                        clienteService.listarClientesPorEstado(EstadoCliente.ACTIVO)
                )
                .expectNext(c1)
                .verifyComplete();
    }

    @Test
    void deberiaObtenerClientesActivosPaginados() {

        PaginacionRequest request = mock(PaginacionRequest.class);
        Paginacion paginacion = mock(Paginacion.class);

        Cliente c1 = Cliente.builder().id(1L).build();

        when(busquedaMapper.toPaginacion(request))
                .thenReturn(paginacion);

        when(obtenerClientesActivosPaginadosUseCase.ejecutar(paginacion))
                .thenReturn(Flux.just(c1));

        StepVerifier.create(clienteService.obtenerClientesActivosPaginados(request))
                .expectNext(c1)
                .verifyComplete();

        verify(busquedaMapper).toPaginacion(request);
    }

    @Test
    void deberiaContarClientesActivos() {

        when(obtenerClientesActivosPaginadosUseCase.contarTotal())
                .thenReturn(Mono.just(10L));

        StepVerifier.create(clienteService.contarClientesActivos())
                .expectNext(10L)
                .verifyComplete();
    }

    @Test
    void deberiaEjecutarBusquedaAvanzada() {

        BusquedaAvanzadaRequest request = mock(BusquedaAvanzadaRequest.class);

        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);
        Paginacion paginacion = mock(Paginacion.class);

        Cliente c1 = Cliente.builder().id(1L).build();

        when(busquedaMapper.toCriteriosBusqueda(request))
                .thenReturn(criterios);

        when(busquedaMapper.toPaginacion(request))
                .thenReturn(paginacion);

        when(buscarClientesAvanzadaUseCase.ejecutar(criterios, paginacion))
                .thenReturn(Flux.just(c1));

        StepVerifier.create(clienteService.busquedaAvanzada(request))
                .expectNext(c1)
                .verifyComplete();

        verify(busquedaMapper).toCriteriosBusqueda(request);
        verify(busquedaMapper).toPaginacion(request);
    }

    @Test
    void deberiaContarBusquedaAvanzada() {

        BusquedaAvanzadaRequest request = mock(BusquedaAvanzadaRequest.class);
        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);

        when(busquedaMapper.toCriteriosBusqueda(request))
                .thenReturn(criterios);

        when(buscarClientesAvanzadaUseCase.contarResultados(criterios))
                .thenReturn(Mono.just(5L));

        StepVerifier.create(clienteService.contarBusquedaAvanzada(request))
                .expectNext(5L)
                .verifyComplete();
    }

    @Test
    void deberiaObtenerProximoId() {

        when(obtenerProximoIdUseCase.ejecutar())
                .thenReturn(Mono.just(100L));

        StepVerifier.create(clienteService.obtenerProximoId())
                .expectNext(100L)
                .verifyComplete();
    }

    @Test
    void deberiaActualizarCliente() {

        Cliente cliente = Cliente.builder().id(1L).build();

        when(actualizarClienteUseCase.ejecutar(1L, cliente))
                .thenReturn(Mono.just(cliente));

        StepVerifier.create(clienteService.actualizarCliente(1L, cliente))
                .expectNext(cliente)
                .verifyComplete();

        verify(actualizarClienteUseCase).ejecutar(1L, cliente);
    }

    @Test
    void deberiaEliminarCliente() {

        when(eliminarClienteLogicoUseCase.ejecutar(1L))
                .thenReturn(Mono.empty());

        StepVerifier.create(clienteService.eliminarCliente(1L))
                .verifyComplete();

        verify(eliminarClienteLogicoUseCase).ejecutar(1L);
    }
}