package com.reto.tecnico.clientes.aplicacion.usecase;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.dominio.port.ClienteRepositoryPort;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Collections;
import java.util.Set;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GuardarClienteUseCaseTest {

    @Mock
    private ClienteRepositoryPort clienteRepository;

    @Mock
    private Validator validator;

    @InjectMocks
    private GuardarClienteUseCase useCase;

    @Test
    void deberiaGuardarClienteCorrectamente() {

        Cliente cliente = Cliente.builder()
                .nombre("Juan")
                .apellido("Perez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();

        Cliente guardado = Cliente.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Perez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();

        when(validator.validate(cliente))
                .thenReturn(Collections.emptySet());

        when(clienteRepository.save(cliente))
                .thenReturn(Mono.just(guardado));

        Mono<Cliente> resultado = useCase.ejecutar(cliente);

        StepVerifier.create(resultado)
                .expectNextMatches(c -> c.getId() == 1L)
                .verifyComplete();

        verify(clienteRepository).save(cliente);
    }

    @Test
    void deberiaRetornarErrorCuandoValidacionFalla() {

        Cliente cliente = Cliente.builder()
                .nombre("")
                .apellido("Perez")
                .edad(25)
                .build();

        Path path = mock(Path.class);
        when(path.toString()).thenReturn("nombre");

        ConstraintViolation<Cliente> violation = mock(ConstraintViolation.class);

        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("no puede estar vacío");

        when(validator.validate(cliente))
                .thenReturn(Set.of(violation));

        Mono<Cliente> resultado = useCase.ejecutar(cliente);

        StepVerifier.create(resultado)
                .expectError(IllegalArgumentException.class)
                .verify();

        verify(clienteRepository, never()).save(any());
    }

    @Test
    void deberiaPropagarErrorCuandoFallaElGuardado() {

        Cliente cliente = Cliente.builder()
                .nombre("Juan")
                .apellido("Perez")
                .edad(25)
                .build();

        when(validator.validate(cliente))
                .thenReturn(Collections.emptySet());

        when(clienteRepository.save(cliente))
                .thenReturn(Mono.error(new RuntimeException("DB error")));

        Mono<Cliente> resultado = useCase.ejecutar(cliente);

        StepVerifier.create(resultado)
                .expectError(RuntimeException.class)
                .verify();

        verify(clienteRepository).save(cliente);
    }
}