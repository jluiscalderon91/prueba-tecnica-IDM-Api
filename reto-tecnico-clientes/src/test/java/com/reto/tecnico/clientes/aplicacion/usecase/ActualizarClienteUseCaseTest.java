package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.exception.ClienteNoEncontradoException;
import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActualizarClienteUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @Mock
    private Validator validator;

    @Mock
    private TransactionalOperator transactionalOperator;

    @InjectMocks
    private ActualizarClienteUseCase useCase;

    private Cliente cliente;

    @BeforeEach
    void setUp() {
        cliente = Cliente.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Perez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();
    }

    @Test
    void deberiaActualizarClienteCorrectamente() {

        when(validator.validate(cliente))
                .thenReturn(Collections.emptySet());

        when(clienteRepository.findById(1L))
                .thenReturn(Mono.just(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenReturn(Mono.just(cliente));

        when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mono<Cliente> resultado = useCase.ejecutar(1L, cliente);

        StepVerifier.create(resultado)
                .expectNextMatches(c -> c.getNombre().equals("Juan"))
                .verifyComplete();

        verify(clienteRepository).findById(1L);
        verify(clienteRepository).save(cliente);
    }

    @Test
    void deberiaRetornarErrorCuandoClienteNoExiste() {

        when(validator.validate(cliente))
                .thenReturn(Collections.emptySet());

        when(clienteRepository.findById(1L))
                .thenReturn(Mono.empty());

        when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mono<Cliente> resultado = useCase.ejecutar(1L, cliente);

        StepVerifier.create(resultado)
                .expectError(ClienteNoEncontradoException.class)
                .verify();

        verify(clienteRepository).findById(1L);
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deberiaRetornarErrorCuandoValidacionFalla() {

        // Mock correcto de Path
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("nombre");

        ConstraintViolation<Cliente> violation =
                mock(ConstraintViolation.class);

        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("no puede estar vacío");

        when(validator.validate(cliente))
                .thenReturn(Set.of(violation));

        Mono<Cliente> resultado = useCase.ejecutar(1L, cliente);

        StepVerifier.create(resultado)
                .expectError(IllegalArgumentException.class)
                .verify();

        verify(clienteRepository, never()).findById(any());
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deberiaRetornarErrorCuandoSaveFalla() {

        when(validator.validate(cliente))
                .thenReturn(Collections.emptySet());

        when(clienteRepository.findById(1L))
                .thenReturn(Mono.just(cliente));

        when(clienteRepository.save(any(Cliente.class)))
                .thenReturn(Mono.error(new RuntimeException("Error DB")));

        when(transactionalOperator.transactional(any(Mono.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Mono<Cliente> resultado = useCase.ejecutar(1L, cliente);

        StepVerifier.create(resultado)
                .expectError(RuntimeException.class)
                .verify();

        verify(clienteRepository).findById(1L);
        verify(clienteRepository).save(cliente);
    }
}