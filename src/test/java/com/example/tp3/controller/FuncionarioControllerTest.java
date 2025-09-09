package com.example.tp3.controller;

import com.example.tp3.model.Funcionario;
import com.example.tp3.service.FuncionarioService;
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

@WebMvcTest(FuncionarioController.class)
class FuncionarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FuncionarioService funcionarioService;

    private Funcionario funcionario1;
    private Funcionario funcionario2;

    @BeforeEach
    void setup() {
        funcionario1 = new Funcionario();
        funcionario1.setId(1L);
        funcionario1.setNome("João Silva");
        funcionario1.setCargo("Desenvolvedor");
        funcionario1.setSalario(5000.0);

        funcionario2 = new Funcionario();
        funcionario2.setId(2L);
        funcionario2.setNome("Maria Souza");
        funcionario2.setCargo("Analista");
        funcionario2.setSalario(4500.0);
    }

    @Test
    void deveListarFuncionarios() throws Exception {
        Mockito.when(funcionarioService.listar()).thenReturn(Arrays.asList(funcionario1, funcionario2));

        mockMvc.perform(get("/funcionarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("João Silva"))
                .andExpect(jsonPath("$[1].nome").value("Maria Souza"));
    }

    @Test
    void deveCriarFuncionario() throws Exception {
        Funcionario novo = new Funcionario();
        novo.setId(3L);
        novo.setNome("Carlos Lima");
        novo.setCargo("Gerente");
        novo.setSalario(7000.0);

        Mockito.when(funcionarioService.salvar(any(Funcionario.class))).thenReturn(novo);

        mockMvc.perform(post("/funcionarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novo)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Carlos Lima"))
                .andExpect(jsonPath("$.cargo").value("Gerente"))
                .andExpect(jsonPath("$.salario").value(7000.0));
    }

    @Test
    void deveAtualizarFuncionario() throws Exception {
        Funcionario atualizado = new Funcionario();
        atualizado.setId(1L);
        atualizado.setNome("João Silva Atualizado");
        atualizado.setCargo("Arquiteto de Software");
        atualizado.setSalario(9000.0);

        Mockito.when(funcionarioService.salvar(any(Funcionario.class))).thenReturn(atualizado);

        mockMvc.perform(put("/funcionarios/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Silva Atualizado"))
                .andExpect(jsonPath("$.cargo").value("Arquiteto de Software"))
                .andExpect(jsonPath("$.salario").value(9000.0));
    }

    @Test
    void deveDeletarFuncionario() throws Exception {
        mockMvc.perform(delete("/funcionarios/1"))
                .andExpect(status().isOk());
    }
}
