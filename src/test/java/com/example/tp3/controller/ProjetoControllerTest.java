package com.example.tp3.controller;

import com.example.tp3.model.Projeto;
import com.example.tp3.service.ProjetoService;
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

@WebMvcTest(ProjetoController.class)
class ProjetoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProjetoService projetoService;

    private Projeto projeto1;
    private Projeto projeto2;

    @BeforeEach
    void setup() {
        projeto1 = new Projeto();
        projeto1.setId(1L);
        projeto1.setNome("Sistema de Vendas");
        projeto1.setDescricao("Plataforma para gestão de vendas");
        projeto1.setOrcamento(50000.0);

        projeto2 = new Projeto();
        projeto2.setId(2L);
        projeto2.setNome("App Mobile");
        projeto2.setDescricao("Aplicativo de pedidos online");
        projeto2.setOrcamento(30000.0);
    }

    @Test
    void deveListarTodosOsProjetos() throws Exception {
        Mockito.when(projetoService.listarTodos()).thenReturn(Arrays.asList(projeto1, projeto2));

        mockMvc.perform(get("/projetos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Sistema de Vendas"))
                .andExpect(jsonPath("$[1].nome").value("App Mobile"));
    }

    @Test
    void deveBuscarProjetoPorId_Encontrado() throws Exception {
        Mockito.when(projetoService.buscarPorId(1L)).thenReturn(Optional.of(projeto1));

        mockMvc.perform(get("/projetos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Sistema de Vendas"))
                .andExpect(jsonPath("$.orcamento").value(50000.0));
    }

    @Test
    void deveBuscarProjetoPorId_NaoEncontrado() throws Exception {
        Mockito.when(projetoService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projetos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarNovoProjeto() throws Exception {
        Projeto novo = new Projeto();
        novo.setId(3L);
        novo.setNome("E-commerce");
        novo.setDescricao("Loja virtual completa");
        novo.setOrcamento(75000.0);

        Mockito.when(projetoService.salvar(any(Projeto.class))).thenReturn(novo);

        mockMvc.perform(post("/projetos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("E-commerce"))
                .andExpect(jsonPath("$.orcamento").value(75000.0));
    }

    @Test
    void deveAtualizarProjetoExistente() throws Exception {
        Projeto atualizado = new Projeto();
        atualizado.setId(1L);
        atualizado.setNome("Sistema de Vendas Atualizado");
        atualizado.setDescricao("Plataforma de vendas com novos módulos");
        atualizado.setOrcamento(60000.0);

        Mockito.when(projetoService.atualizar(eq(1L), any(Projeto.class))).thenReturn(atualizado);

        mockMvc.perform(put("/projetos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Sistema de Vendas Atualizado"))
                .andExpect(jsonPath("$.orcamento").value(60000.0));
    }

    @Test
    void deveRetornarNotFoundAoAtualizarProjetoInexistente() throws Exception {
        Projeto inexistente = new Projeto();
        inexistente.setNome("Fantasma");
        inexistente.setDescricao("Nunca será salvo");
        inexistente.setOrcamento(0.0);

        Mockito.when(projetoService.atualizar(eq(99L), any(Projeto.class)))
                .thenThrow(new RuntimeException("Projeto não encontrado"));

        mockMvc.perform(put("/projetos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inexistente)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveDeletarProjeto() throws Exception {
        mockMvc.perform(delete("/projetos/1"))
                .andExpect(status().isNoContent());
    }
}
