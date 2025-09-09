package com.example.tp3.controller;

import com.example.tp3.model.Produto;
import com.example.tp3.service.ProdutoService;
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

@WebMvcTest(ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProdutoService produtoService;

    private Produto produto1;
    private Produto produto2;

    @BeforeEach
    void setup() {
        produto1 = new Produto();
        produto1.setId(1L);
        produto1.setNome("Notebook");
        produto1.setPreco(3500.0);
        produto1.setDescricao("Notebook Gamer");

        produto2 = new Produto();
        produto2.setId(2L);
        produto2.setNome("Smartphone");
        produto2.setPreco(2000.0);
        produto2.setDescricao("Celular Android");
    }

    @Test
    void deveListarTodosOsProdutos() throws Exception {
        Mockito.when(produtoService.listarTodos()).thenReturn(Arrays.asList(produto1, produto2));

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Notebook"))
                .andExpect(jsonPath("$[1].nome").value("Smartphone"));
    }

    @Test
    void deveBuscarProdutoPorId_Encontrado() throws Exception {
        Mockito.when(produtoService.buscarPorId(1L)).thenReturn(Optional.of(produto1));

        mockMvc.perform(get("/produtos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook"))
                .andExpect(jsonPath("$.preco").value(3500.0));
    }

    @Test
    void deveBuscarProdutoPorId_NaoEncontrado() throws Exception {
        Mockito.when(produtoService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/produtos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveCriarNovoProduto() throws Exception {
        Produto novo = new Produto();
        novo.setId(3L);
        novo.setNome("Monitor");
        novo.setPreco(1200.0);
        novo.setDescricao("Monitor Full HD");

        Mockito.when(produtoService.salvar(any(Produto.class))).thenReturn(novo);

        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Monitor"))
                .andExpect(jsonPath("$.preco").value(1200.0));
    }

    @Test
    void deveAtualizarProdutoExistente() throws Exception {
        Produto atualizado = new Produto();
        atualizado.setId(1L);
        atualizado.setNome("Notebook Atualizado");
        atualizado.setPreco(4000.0);
        atualizado.setDescricao("Notebook Gamer Atualizado");

        Mockito.when(produtoService.atualizar(eq(1L), any(Produto.class))).thenReturn(atualizado);

        mockMvc.perform(put("/produtos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook Atualizado"))
                .andExpect(jsonPath("$.preco").value(4000.0));
    }

    @Test
    void deveRetornarNotFoundAoAtualizarProdutoInexistente() throws Exception {
        Produto inexistente = new Produto();
        inexistente.setNome("Fantasma");
        inexistente.setPreco(0.0);

        Mockito.when(produtoService.atualizar(eq(99L), any(Produto.class)))
                .thenThrow(new RuntimeException("Produto não encontrado"));

        mockMvc.perform(put("/produtos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inexistente)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveDeletarProduto() throws Exception {
        mockMvc.perform(delete("/produtos/1"))
                .andExpect(status().isNoContent());
    }
}
