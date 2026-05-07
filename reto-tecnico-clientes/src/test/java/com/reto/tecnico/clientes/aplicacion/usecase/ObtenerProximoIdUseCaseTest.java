package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObtenerProximoIdUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @InjectMocks
    private ObtenerProximoIdUseCase useCase;

    @Test
    void deberiaRetornarSiguienteIdCuandoExisteMaximo() {

        when(clienteRepository.obtenerMaximoId())
                .thenReturn(Mono.just(5L));

        Mono<Long> resultado = useCase.ejecutar();

        StepVerifier.create(resultado)
                .expectNext(6L)
                .verifyComplete();

        verify(clienteRepository).obtenerMaximoId();
    }

    @Test
    void deberiaRetornarUnoCuandoNoExistenClientes() {

        when(clienteRepository.obtenerMaximoId())
                .thenReturn(Mono.empty());

        Mono<Long> resultado = useCase.ejecutar();

        StepVerifier.create(resultado)
                .expectNext(1L)
                .verifyComplete();

        verify(clienteRepository).obtenerMaximoId();
    }

    @Test
    void deberiaRetornarUnoCuandoMaximoEsNulo() {

        when(clienteRepository.obtenerMaximoId())
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar())
                .expectNext(1L)
                .verifyComplete();
    }

    @Test
    void deberiaPropagarErrorCuandoFallaRepositorio() {

        when(clienteRepository.obtenerMaximoId())
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        StepVerifier.create(useCase.ejecutar())
                .expectError(RuntimeException.class)
                .verify();

        verify(clienteRepository).obtenerMaximoId();
    }
}