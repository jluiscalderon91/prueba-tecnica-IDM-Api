package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.model.Paginacion;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtenerClientesActivosPaginadosUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @InjectMocks
    private ObtenerClientesActivosPaginadosUseCase useCase;

    @Test
    void deberiaObtenerClientesActivosPaginadosCorrectamente() {

        Paginacion paginacion = mock(Paginacion.class);

        when(paginacion.getPagina()).thenReturn(1);
        when(paginacion.getTamanio()).thenReturn(2);
        when(paginacion.calcularOffset()).thenReturn(0L);

        Cliente c1 = Cliente.builder().id(1L).nombre("Juan").build();
        Cliente c2 = Cliente.builder().id(2L).nombre("Pedro").build();
        Cliente c3 = Cliente.builder().id(3L).nombre("Maria").build();

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.fromIterable(List.of(c1, c2, c3)));

        Flux<Cliente> resultado = useCase.ejecutar(paginacion);

        StepVerifier.create(resultado)
                .expectNext(c1, c2)
                .verifyComplete();

        verify(clienteRepository).findAllByEstado(EstadoCliente.ACTIVO.name());
    }

    @Test
    void deberiaAplicarPaginacionSkipTakeCorrectamente() {

        Paginacion paginacion = mock(Paginacion.class);

        when(paginacion.getPagina()).thenReturn(2);
        when(paginacion.getTamanio()).thenReturn(1);
        when(paginacion.calcularOffset()).thenReturn(1L);

        Cliente c1 = Cliente.builder().id(1L).build();
        Cliente c2 = Cliente.builder().id(2L).build();
        Cliente c3 = Cliente.builder().id(3L).build();

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.just(c1, c2, c3));

        Flux<Cliente> resultado = useCase.ejecutar(paginacion);

        StepVerifier.create(resultado)
                .expectNext(c2)
                .verifyComplete();
    }

    @Test
    void deberiaRetornarFlujoVacioCuandoNoHayClientes() {

        Paginacion paginacion = mock(Paginacion.class);

        when(paginacion.getPagina()).thenReturn(1);
        when(paginacion.getTamanio()).thenReturn(10);
        when(paginacion.calcularOffset()).thenReturn(0L);

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.empty());

        StepVerifier.create(useCase.ejecutar(paginacion))
                .verifyComplete();
    }

    @Test
    void deberiaContarTotalDeClientesActivos() {

        when(clienteRepository.countByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Mono.just(5L));

        Mono<Long> resultado = useCase.contarTotal();

        StepVerifier.create(resultado)
                .expectNext(5L)
                .verifyComplete();

        verify(clienteRepository).countByEstado(EstadoCliente.ACTIVO.name());
    }

    @Test
    void deberiaPropagarErrorEnConsulta() {

        Paginacion paginacion = mock(Paginacion.class);

        when(paginacion.getPagina()).thenReturn(1);
        when(paginacion.getTamanio()).thenReturn(10);
        when(paginacion.calcularOffset()).thenReturn(0L);

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.error(new RuntimeException("DB error")));

        StepVerifier.create(useCase.ejecutar(paginacion))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void deberiaPropagarErrorEnConteo() {

        when(clienteRepository.countByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        StepVerifier.create(useCase.contarTotal())
                .expectError(RuntimeException.class)
                .verify();
    }
}