package com.example.tp3.service;

import com.example.tp3.model.Projeto;
import com.example.tp3.repository.ProjetoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjetoService {

    private final ProjetoRepository repository;

    public ProjetoService(ProjetoRepository repository) {
        this.repository = repository;
    }

    public List<Projeto> listarTodos() {
        return repository.findAll();
    }

    public Optional<Projeto> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Projeto salvar(Projeto projeto) {
        return repository.save(projeto);
    }

    public Projeto atualizar(Long id, Projeto projeto) {
        return repository.findById(id)
                .map(p -> {
                    p.setNome(projeto.getNome());
                    p.setDescricao(projeto.getDescricao());
                    p.setOrcamento(projeto.getOrcamento());
                    return repository.save(p);
                }).orElseThrow(() -> new RuntimeException("Projeto não encontrado"));
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }
}
