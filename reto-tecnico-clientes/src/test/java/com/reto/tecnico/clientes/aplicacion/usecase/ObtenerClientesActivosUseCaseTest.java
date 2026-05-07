package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtenerClientesActivosUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @InjectMocks
    private ObtenerClientesActivosUseCase useCase;

    @Test
    void deberiaObtenerClientesActivosCorrectamente() {

        Cliente c1 = Cliente.builder().id(1L).nombre("Juan").build();
        Cliente c2 = Cliente.builder().id(2L).nombre("Pedro").build();

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.fromIterable(List.of(c1, c2)));

        Flux<Cliente> resultado = useCase.ejecutar();

        StepVerifier.create(resultado)
                .expectNext(c1, c2)
                .verifyComplete();

        verify(clienteRepository).findAllByEstado(EstadoCliente.ACTIVO.name());
    }

    @Test
    void deberiaRetornarFlujoVacioCuandoNoHayClientesActivos() {

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.empty());

        StepVerifier.create(useCase.ejecutar())
                .verifyComplete();

        verify(clienteRepository).findAllByEstado(EstadoCliente.ACTIVO.name());
    }

    @Test
    void deberiaPropagarErrorCuandoFallaElRepositorio() {

        when(clienteRepository.findAllByEstado(EstadoCliente.ACTIVO.name()))
                .thenReturn(Flux.error(new RuntimeException("DB error")));

        StepVerifier.create(useCase.ejecutar())
                .expectError(RuntimeException.class)
                .verify();

        verify(clienteRepository).findAllByEstado(EstadoCliente.ACTIVO.name());
    }
}