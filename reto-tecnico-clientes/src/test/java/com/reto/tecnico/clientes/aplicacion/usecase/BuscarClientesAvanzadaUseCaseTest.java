package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.CriteriosBusqueda;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
import com.reto.tecnico.clientes.dominio.model.CriterioOrdenamiento;
import com.reto.tecnico.clientes.dominio.model.DireccionOrdenamiento;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuscarClientesAvanzadaUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @InjectMocks
    private BuscarClientesAvanzadaUseCase useCase;

    @Test
    void deberiaEjecutarBusquedaAvanzadaCorrectamente() {

        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);
        Paginacion paginacion = mock(Paginacion.class);

        when(criterios.getNombre()).thenReturn("Juan");
        when(criterios.getApellido()).thenReturn("Perez");
        when(criterios.getEdadMinima()).thenReturn(18);
        when(criterios.getEdadMaxima()).thenReturn(50);

        CriterioOrdenamiento orden = mock(CriterioOrdenamiento.class);
        DireccionOrdenamiento direccion = mock(DireccionOrdenamiento.class);

        when(criterios.getCriterioOrdenamiento()).thenReturn(orden);
        when(criterios.getDireccionOrdenamiento()).thenReturn(direccion);
        when(orden.getCampo()).thenReturn("nombre");
        when(direccion.getValor()).thenReturn("ASC");

        when(paginacion.calcularOffset()).thenReturn(0L);
        when(paginacion.getTamanio()).thenReturn(10);

        Cliente c1 = Cliente.builder().id(1L).nombre("Juan").build();
        Cliente c2 = Cliente.builder().id(2L).nombre("Pedro").build();

        when(clienteRepository.busquedaAvanzada(
                "Juan",
                "Perez",
                18,
                50,
                "nombre",
                "ASC"
        )).thenReturn(Flux.just(c1, c2));

        Flux<Cliente> resultado = useCase.ejecutar(criterios, paginacion);

        StepVerifier.create(resultado)
                .expectNext(c1, c2)
                .verifyComplete();

        verify(clienteRepository).busquedaAvanzada(
                "Juan",
                "Perez",
                18,
                50,
                "nombre",
                "ASC"
        );
    }

    @Test
    void deberiaAplicarPaginacionSkipTake() {

        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);
        Paginacion paginacion = mock(Paginacion.class);

        when(criterios.getNombre()).thenReturn("Juan");
        when(criterios.getApellido()).thenReturn("Perez");
        when(criterios.getEdadMinima()).thenReturn(18);
        when(criterios.getEdadMaxima()).thenReturn(50);

        CriterioOrdenamiento orden = mock(CriterioOrdenamiento.class);
        DireccionOrdenamiento direccion = mock(DireccionOrdenamiento.class);

        when(criterios.getCriterioOrdenamiento()).thenReturn(orden);
        when(criterios.getDireccionOrdenamiento()).thenReturn(direccion);
        when(orden.getCampo()).thenReturn("nombre");
        when(direccion.getValor()).thenReturn("ASC");

        when(paginacion.calcularOffset()).thenReturn(1L);
        when(paginacion.getTamanio()).thenReturn(1);

        Cliente c1 = Cliente.builder().id(1L).build();
        Cliente c2 = Cliente.builder().id(2L).build();
        Cliente c3 = Cliente.builder().id(3L).build();

        when(clienteRepository.busquedaAvanzada(
                anyString(), anyString(),
                anyInt(), anyInt(),
                anyString(), anyString()
        )).thenReturn(Flux.just(c1, c2, c3));

        Flux<Cliente> resultado = useCase.ejecutar(criterios, paginacion);

        StepVerifier.create(resultado)
                .expectNext(c2)
                .verifyComplete();
    }

    @Test
    void deberiaContarResultadosCorrectamente() {

        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);

        when(criterios.getNombre()).thenReturn("Juan");
        when(criterios.getApellido()).thenReturn("Perez");
        when(criterios.getEdadMinima()).thenReturn(18);
        when(criterios.getEdadMaxima()).thenReturn(50);

        when(clienteRepository.contarBusquedaAvanzada(
                "Juan",
                "Perez",
                18,
                50
        )).thenReturn(Mono.just(5L));

        Mono<Long> resultado = useCase.contarResultados(criterios);

        StepVerifier.create(resultado)
                .expectNext(5L)
                .verifyComplete();

        verify(clienteRepository).contarBusquedaAvanzada(
                "Juan",
                "Perez",
                18,
                50
        );
    }

    @Test
    void deberiaRetornarFlujoVacio() {

        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);
        Paginacion paginacion = mock(Paginacion.class);

        when(criterios.getNombre()).thenReturn("Juan");
        when(criterios.getApellido()).thenReturn("Perez");
        when(criterios.getEdadMinima()).thenReturn(18);
        when(criterios.getEdadMaxima()).thenReturn(50);

        CriterioOrdenamiento orden = mock(CriterioOrdenamiento.class);
        DireccionOrdenamiento direccion = mock(DireccionOrdenamiento.class);

        when(criterios.getCriterioOrdenamiento()).thenReturn(orden);
        when(criterios.getDireccionOrdenamiento()).thenReturn(direccion);
        when(orden.getCampo()).thenReturn("nombre");
        when(direccion.getValor()).thenReturn("ASC");

        when(paginacion.calcularOffset()).thenReturn(0L);
        when(paginacion.getTamanio()).thenReturn(10);

        when(clienteRepository.busquedaAvanzada(
                anyString(), anyString(),
                anyInt(), anyInt(),
                anyString(), anyString()
        )).thenReturn(Flux.empty());

        StepVerifier.create(useCase.ejecutar(criterios, paginacion))
                .verifyComplete();
    }

    @Test
    void deberiaPropagarError() {

        CriteriosBusqueda criterios = mock(CriteriosBusqueda.class);
        Paginacion paginacion = mock(Paginacion.class);

        when(criterios.getNombre()).thenReturn("Juan");
        when(criterios.getApellido()).thenReturn("Perez");
        when(criterios.getEdadMinima()).thenReturn(18);
        when(criterios.getEdadMaxima()).thenReturn(50);

        CriterioOrdenamiento orden = mock(CriterioOrdenamiento.class);
        DireccionOrdenamiento direccion = mock(DireccionOrdenamiento.class);

        when(criterios.getCriterioOrdenamiento()).thenReturn(orden);
        when(criterios.getDireccionOrdenamiento()).thenReturn(direccion);
        when(orden.getCampo()).thenReturn("nombre");
        when(direccion.getValor()).thenReturn("ASC");

        when(paginacion.calcularOffset()).thenReturn(0L);
        when(paginacion.getTamanio()).thenReturn(10);

        when(clienteRepository.busquedaAvanzada(
                anyString(), anyString(),
                anyInt(), anyInt(),
                anyString(), anyString()
        )).thenReturn(Flux.error(new RuntimeException("DB error")));

        StepVerifier.create(useCase.ejecutar(criterios, paginacion))
                .expectError(RuntimeException.class)
                .verify();
    }
}