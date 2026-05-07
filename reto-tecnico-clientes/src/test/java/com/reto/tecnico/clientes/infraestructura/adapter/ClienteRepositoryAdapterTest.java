package com.reto.tecnico.clientes.infraestructura.adapter;

import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.infraestructura.repository.ClienteR2dbcRepository;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.DatabaseClient.GenericExecuteSpec;
import org.springframework.r2dbc.core.RowsFetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteRepositoryAdapterTest {

    @Mock
    private ClienteR2dbcRepository repository;

    @Mock
    private DatabaseClient databaseClient;

    @InjectMocks
    private ClienteRepositoryAdapter adapter;

    private Cliente cliente;
    private Cliente cliente2;

    private GenericExecuteSpec executeSpec;
    private RowsFetchSpec<Row> rowsFetchSpec;

    @BeforeEach
    void setUp() {
        cliente = Cliente.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Pérez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();

        cliente2 = Cliente.builder()
                .id(2L)
                .nombre("María")
                .apellido("García")
                .edad(30)
                .estado(EstadoCliente.ACTIVO)
                .build();

        executeSpec = mock(GenericExecuteSpec.class);
        rowsFetchSpec = mock(RowsFetchSpec.class);
    }

    @Test
    void cuandoGuardarCliente_deberiaRetornarClienteGuardado() {
        when(repository.save(any(Cliente.class))).thenReturn(Mono.just(cliente));

        Mono<Cliente> resultado = adapter.save(cliente);

        StepVerifier.create(resultado)
                .expectNext(cliente)
                .verifyComplete();

        verify(repository).save(cliente);
    }

    @Test
    void cuandoExisteId_deberiaRetornarTrue() {
        when(repository.existsById(anyLong())).thenReturn(Mono.just(true));

        Mono<Boolean> resultado = adapter.existsById(1L);

        StepVerifier.create(resultado)
                .expectNext(true)
                .verifyComplete();

        verify(repository).existsById(1L);
    }

    @Test
    void cuandoBuscarPorEstadoActivo_deberiaRetornarClientesActivos() {
        when(repository.findAllByEstado(anyString()))
                .thenReturn(Flux.just(cliente, cliente2));

        Flux<Cliente> resultado = adapter.findAllByEstado("ACTIVO");

        StepVerifier.create(resultado)
                .expectNext(cliente)
                .expectNext(cliente2)
                .verifyComplete();

        verify(repository).findAllByEstado("ACTIVO");
    }

    @Test
    void cuandoObtenerMaximoId_deberiaRetornarIdMaximo() {
        when(repository.obtenerMaximoId()).thenReturn(Mono.just(100L));

        Mono<Long> resultado = adapter.obtenerMaximoId();

        StepVerifier.create(resultado)
                .expectNext(100L)
                .verifyComplete();

        verify(repository).obtenerMaximoId();
    }

    @Test
    void cuandoBuscarClientePorId_deberiaRetornarCliente() {
        when(repository.findById(anyLong())).thenReturn(Mono.just(cliente));

        Mono<Cliente> resultado = adapter.findById(1L);

        StepVerifier.create(resultado)
                .expectNext(cliente)
                .verifyComplete();

        verify(repository).findById(1L);
    }

    @Test
    void cuandoContarClientesPorEstado_deberiaRetornarCount() {
        when(repository.countByEstado(anyString())).thenReturn(Mono.just(5L));

        Mono<Long> resultado = adapter.countByEstado("ACTIVO");

        StepVerifier.create(resultado)
                .expectNext(5L)
                .verifyComplete();

        verify(repository).countByEstado("ACTIVO");
    }

    // ======================
    // Tests de búsqueda avanzada
    // ======================

    @Test
    void cuandoBusquedaAvanzada_deberiaRetornarClientes() {
        // Mock DatabaseClient SQL
        when(databaseClient.sql(anyString())).thenReturn(executeSpec);
        when(executeSpec.bind(anyString(), any())).thenReturn(executeSpec);

        // Mock de map que devuelve RowsFetchSpec<Cliente>
        @SuppressWarnings("unchecked")
        RowsFetchSpec<Cliente> rowsFetchSpecCliente = mock(RowsFetchSpec.class);

        when(executeSpec.map(any(BiFunction.class))).thenReturn(rowsFetchSpecCliente);
        when(rowsFetchSpecCliente.all()).thenReturn(Flux.just(cliente, cliente2));

        Flux<Cliente> resultado = adapter.busquedaAvanzada("Juan", null, null, null, "nombre", "ASC");

        StepVerifier.create(resultado)
                .expectNext(cliente)
                .expectNext(cliente2)
                .verifyComplete();

        verify(databaseClient).sql(contains("SELECT * FROM Cliente"));
    }

    @Test
    void cuandoContarBusquedaAvanzada_deberiaRetornarConteo() {
        // Mock DatabaseClient SQL
        when(databaseClient.sql(anyString())).thenReturn(executeSpec);
        when(executeSpec.bind(anyString(), any())).thenReturn(executeSpec);

        // Mock RowsFetchSpec<Long> para contar
        @SuppressWarnings("unchecked")
        RowsFetchSpec<Long> rowsFetchSpecLong = mock(RowsFetchSpec.class);

        when(executeSpec.map(any(BiFunction.class))).thenReturn(rowsFetchSpecLong);
        when(rowsFetchSpecLong.one()).thenReturn(Mono.just(2L));

        Mono<Long> resultado = adapter.contarBusquedaAvanzada("Juan", null, null, null);

        StepVerifier.create(resultado)
                .expectNext(2L)
                .verifyComplete();

        verify(databaseClient).sql(contains("SELECT COUNT(*) FROM Cliente"));
    }

    @Test
    void cuandoMapearCliente_deberiaRetornarClienteCorrectamente() throws Exception {
        // Mock Row y RowMetadata
        Row row = mock(Row.class);
        RowMetadata metadata = mock(RowMetadata.class);

        when(row.get("id", Long.class)).thenReturn(1L);
        when(row.get("nombre", String.class)).thenReturn("Juan");
        when(row.get("apellido", String.class)).thenReturn("Pérez");
        when(row.get("edad", Integer.class)).thenReturn(30);
        when(row.get("estado", String.class)).thenReturn("ACTIVO");

        // Usar reflection para invocar el método privado
        java.lang.reflect.Method method = ClienteRepositoryAdapter.class
                .getDeclaredMethod("mapearCliente", Row.class, RowMetadata.class);
        method.setAccessible(true);

        Cliente clienteMapeado = (Cliente) method.invoke(adapter, row, metadata);

        // Verificaciones
        assertNotNull(clienteMapeado);
        assertEquals(1L, clienteMapeado.getId());
        assertEquals("Juan", clienteMapeado.getNombre());
        assertEquals("Pérez", clienteMapeado.getApellido());
        assertEquals(30, clienteMapeado.getEdad());
        assertEquals(EstadoCliente.ACTIVO, clienteMapeado.getEstado());
    }
}