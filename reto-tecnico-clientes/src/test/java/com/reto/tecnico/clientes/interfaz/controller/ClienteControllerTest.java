package com.reto.tecnico.clientes.interfaz.controller;

import com.reto.tecnico.clientes.aplicacion.service.ClienteService;
import com.reto.tecnico.clientes.dominio.model.Cliente;
import com.reto.tecnico.clientes.dominio.model.EstadoCliente;
import com.reto.tecnico.clientes.interfaz.dto.ClienteRequest;
import com.reto.tecnico.clientes.interfaz.dto.ClienteResponse;
import com.reto.tecnico.clientes.interfaz.mapper.ClienteMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @Mock
    private ClienteMapper clienteMapper;

    private WebTestClient webTestClient;

    private Cliente cliente;
    private ClienteRequest request;
    private ClienteResponse response;

    @BeforeEach
    void setUp() {

        ClienteController controller =
                new ClienteController(clienteService, clienteMapper);

        webTestClient = WebTestClient.bindToController(controller)
                .build();

        cliente = Cliente.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Perez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();

        request = new ClienteRequest();
        request.setNombre("Juan");
        request.setApellido("Perez");
        request.setEdad(25);
        request.setEstado(EstadoCliente.ACTIVO);

        response = ClienteResponse.builder()
                .id(1L)
                .nombre("Juan")
                .apellido("Perez")
                .edad(25)
                .estado(EstadoCliente.ACTIVO)
                .build();
    }

    // =========================
    // CREATE CLIENTE
    // =========================

    @Test
    void crearCliente() {

        when(clienteMapper.toEntity(any())).thenReturn(cliente);
        when(clienteService.guardarCliente(any())).thenReturn(Mono.just(cliente));
        when(clienteMapper.toResponse(any())).thenReturn(response);

        webTestClient.post()
                .uri("/api/clientes")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(ClienteResponse.class)
                .isEqualTo(response);
    }

    // =========================
    // GET ACTIVOS
    // =========================

    @Test
    void obtenerClientesActivos() {

        when(clienteService.obtenerClientesActivos())
                .thenReturn(Flux.just(cliente));

        when(clienteMapper.toResponse(cliente))
                .thenReturn(response);

        webTestClient.get()
                .uri("/api/clientes/activos")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(ClienteResponse.class)
                .hasSize(1);
    }

    // =========================
    // COUNT ACTIVOS
    // =========================

    @Test
    void contarActivos() {

        when(clienteService.contarClientesActivos())
                .thenReturn(Mono.just(5L));

        webTestClient.get()
                .uri("/api/clientes/activos/count")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Long.class)
                .isEqualTo(5L);
    }

    // =========================
    // BUSQUEDA AVANZADA
    // =========================

    @Test
    void busquedaAvanzada() {

        when(clienteService.busquedaAvanzada(any()))
                .thenReturn(Flux.just(cliente));

        when(clienteMapper.toResponse(cliente))
                .thenReturn(response);

        webTestClient.get()
                .uri("/api/clientes/search")
                .exchange()
                .expectStatus().isOk();
    }

    // =========================
    // PROXIMO ID
    // =========================

    @Test
    void obtenerProximoId() {

        when(clienteService.obtenerProximoId())
                .thenReturn(Mono.just(10L));

        webTestClient.get()
                .uri("/api/clientes/proximo-id")
                .exchange()
                .expectStatus().isOk()
                .expectBody(Long.class)
                .isEqualTo(10L);
    }

    // =========================
    // ACTUALIZAR CLIENTE
    // =========================

    @Test
    void actualizarCliente() {

        when(clienteMapper.toEntity(any())).thenReturn(cliente);
        when(clienteService.actualizarCliente(anyLong(), any()))
                .thenReturn(Mono.just(cliente));
        when(clienteMapper.toResponse(any())).thenReturn(response);

        webTestClient.put()
                .uri("/api/clientes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk();
    }

    // =========================
    // DELETE CLIENTE
    // =========================

    @Test
    void eliminarCliente() {

        when(clienteService.eliminarCliente(1L))
                .thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/clientes/1")
                .exchange()
                .expectStatus().isNoContent();
    }
}