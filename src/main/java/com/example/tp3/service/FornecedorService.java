package com.example.tp3.service;

import com.example.tp3.model.Fornecedor;
import com.example.tp3.repository.FornecedorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FornecedorService {

    private final FornecedorRepository repository;

    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    public List<Fornecedor> listarTodos() {
        return repository.findAll();
    }

    public Optional<Fornecedor> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Fornecedor salvar(Fornecedor fornecedor) {
        return repository.save(fornecedor);
    }

    public Fornecedor atualizar(Long id, Fornecedor fornecedor) {
        return repository.findById(id)
                .map(f -> {
                    f.setNome(fornecedor.getNome());
                    f.setCnpj(fornecedor.getCnpj());
                    f.setTelefone(fornecedor.getTelefone());
                    return repository.save(f);
                }).orElseThrow(() -> new RuntimeException("Fornecedor não encontrado"));
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }
}
