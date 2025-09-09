package com.example.tp3.controller;

import com.example.tp3.model.Cliente;
import com.example.tp3.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClienteService clienteService;

    private Cliente cliente1;
    private Cliente cliente2;

    @BeforeEach
    void setup() {
        cliente1 = new Cliente();
        cliente1.setId(1L);
        cliente1.setNome("João Silva");
        cliente1.setEmail("joao@email.com");
        cliente1.setTelefone("123456789");

        cliente2 = new Cliente();
        cliente2.setId(2L);
        cliente2.setNome("Maria Souza");
        cliente2.setEmail("maria@email.com");
        cliente2.setTelefone("987654321");
    }

    @Test
    void deveListarTodosOsClientes() throws Exception {
        Mockito.when(clienteService.listarTodos()).thenReturn(Arrays.asList(cliente1, cliente2));

        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("João Silva"))
                .andExpect(jsonPath("$[1].nome").value("Maria Souza"));
    }

    @Test
    void deveBuscarClientePorId_Encontrado() throws Exception {
        Mockito.when(clienteService.buscarPorId(1L)).thenReturn(Optional.of(cliente1));

        mockMvc.perform(get("/clientes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Silva"));
    }

    @Test
    void deveBuscarClientePorId_NaoEncontrado() throws Exception {
        Mockito.when(clienteService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/clientes/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarNovoCliente() throws Exception {
        Cliente novo = new Cliente();
        novo.setId(3L);
        novo.setNome("Carlos Pereira");
        novo.setEmail("carlos@email.com");
        novo.setTelefone("111222333");

        Mockito.when(clienteService.salvar(any(Cliente.class))).thenReturn(novo);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carlos Pereira"))
                .andExpect(jsonPath("$.email").value("carlos@email.com"));
    }

    @Test
    void deveAtualizarClienteExistente() throws Exception {
        Cliente atualizado = new Cliente();
        atualizado.setId(1L);
        atualizado.setNome("João Atualizado");
        atualizado.setEmail("joao.atualizado@email.com");
        atualizado.setTelefone("000111222");

        Mockito.when(clienteService.atualizar(eq(1L), any(Cliente.class))).thenReturn(atualizado);

        mockMvc.perform(put("/clientes/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Atualizado"))
                .andExpect(jsonPath("$.email").value("joao.atualizado@email.com"));
    }

    @Test
    void deveRetornarNotFoundAoAtualizarClienteInexistente() throws Exception {
        Cliente clienteInexistente = new Cliente();
        clienteInexistente.setNome("Fantasma");
        clienteInexistente.setEmail("fantasma@email.com");

        Mockito.when(clienteService.atualizar(eq(99L), any(Cliente.class)))
                .thenThrow(new RuntimeException("Cliente não encontrado"));

        mockMvc.perform(put("/clientes/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteInexistente)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveDeletarCliente() throws Exception {
        mockMvc.perform(delete("/clientes/1"))
                .andExpect(status().isNoContent());
    }
}
