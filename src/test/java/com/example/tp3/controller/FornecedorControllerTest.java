package com.example.tp3.controller;

import com.example.tp3.model.Fornecedor;
import com.example.tp3.service.FornecedorService;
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

@WebMvcTest(FornecedorController.class)
class FornecedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FornecedorService fornecedorService;

    private Fornecedor fornecedor1;
    private Fornecedor fornecedor2;

    @BeforeEach
    void setup() {
        fornecedor1 = new Fornecedor();
        fornecedor1.setId(1L);
        fornecedor1.setNome("Fornecedor A");
        fornecedor1.setCnpj("12345678000199");
        fornecedor1.setTelefone("1111-1111");

        fornecedor2 = new Fornecedor();
        fornecedor2.setId(2L);
        fornecedor2.setNome("Fornecedor B");
        fornecedor2.setCnpj("98765432000188");
        fornecedor2.setTelefone("2222-2222");
    }

    @Test
    void deveListarTodosOsFornecedores() throws Exception {
        Mockito.when(fornecedorService.listarTodos()).thenReturn(Arrays.asList(fornecedor1, fornecedor2));

        mockMvc.perform(get("/fornecedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Fornecedor A"))
                .andExpect(jsonPath("$[1].nome").value("Fornecedor B"));
    }

    @Test
    void deveBuscarFornecedorPorId_Encontrado() throws Exception {
        Mockito.when(fornecedorService.buscarPorId(1L)).thenReturn(Optional.of(fornecedor1));

        mockMvc.perform(get("/fornecedores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Fornecedor A"))
                .andExpect(jsonPath("$.cnpj").value("12345678000199"));
    }

    @Test
    void deveBuscarFornecedorPorId_NaoEncontrado() throws Exception {
        Mockito.when(fornecedorService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/fornecedores/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarNovoFornecedor() throws Exception {
        Fornecedor novo = new Fornecedor();
        novo.setId(3L);
        novo.setNome("Fornecedor C");
        novo.setCnpj("11122233000144");
        novo.setTelefone("3333-3333");

        Mockito.when(fornecedorService.salvar(any(Fornecedor.class))).thenReturn(novo);

        mockMvc.perform(post("/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Fornecedor C"))
                .andExpect(jsonPath("$.cnpj").value("11122233000144"));
    }

    @Test
    void deveAtualizarFornecedorExistente() throws Exception {
        Fornecedor atualizado = new Fornecedor();
        atualizado.setId(1L);
        atualizado.setNome("Fornecedor Atualizado");
        atualizado.setCnpj("55566677000199");
        atualizado.setTelefone("4444-4444");

        Mockito.when(fornecedorService.atualizar(eq(1L), any(Fornecedor.class))).thenReturn(atualizado);

        mockMvc.perform(put("/fornecedores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Fornecedor Atualizado"))
                .andExpect(jsonPath("$.cnpj").value("55566677000199"));
    }

    @Test
    void deveRetornarNotFoundAoAtualizarFornecedorInexistente() throws Exception {
        Fornecedor inexistente = new Fornecedor();
        inexistente.setNome("Fantasma");
        inexistente.setCnpj("00000000000000");

        Mockito.when(fornecedorService.atualizar(eq(99L), any(Fornecedor.class)))
                .thenThrow(new RuntimeException("Fornecedor não encontrado"));

        mockMvc.perform(put("/fornecedores/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inexistente)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveDeletarFornecedor() throws Exception {
        mockMvc.perform(delete("/fornecedores/1"))
                .andExpect(status().isNoContent());
    }
}
