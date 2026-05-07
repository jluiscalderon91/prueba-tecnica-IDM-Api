package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.exception.ClienteNoEncontradoException;
import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EliminarClienteLogicoUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @InjectMocks
    private EliminarClienteLogicoUseCase useCase;

    @Test
    void deberiaEliminarLogicamenteClienteCorrectamente() {

        Cliente cliente = Cliente.builder()
                .id(1L)
                .estado(EstadoCliente.ACTIVO)
                .build();

        when(clienteRepository.findById(1L))
                .thenReturn(Mono.just(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        Mono<Void> resultado = useCase.ejecutar(1L);

        StepVerifier.create(resultado)
                .verifyComplete();

        verify(clienteRepository).findById(1L);
        verify(clienteRepository).save(argThat(c ->
                c.getEstado() == EstadoCliente.INACTIVO
        ));
    }

    @Test
    void deberiaRetornarErrorCuandoClienteNoExiste() {

        when(clienteRepository.findById(1L))
                .thenReturn(Mono.empty());

        Mono<Void> resultado = useCase.ejecutar(1L);

        StepVerifier.create(resultado)
                .expectError(ClienteNoEncontradoException.class)
                .verify();

        verify(clienteRepository).findById(1L);
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deberiaPropagarErrorCuandoFallaSave() {

        Cliente cliente = Cliente.builder()
                .id(1L)
                .estado(EstadoCliente.ACTIVO)
                .build();

        when(clienteRepository.findById(1L))
                .thenReturn(Mono.just(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        Mono<Void> resultado = useCase.ejecutar(1L);

        StepVerifier.create(resultado)
                .expectError(RuntimeException.class)
                .verify();

        verify(clienteRepository).findById(1L);
        verify(clienteRepository).save(any(Cliente.class));
    }
}