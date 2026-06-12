package com.example.nota.service;

import com.example.nota.model.Nota;
import com.example.nota.repository.NotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotaService {

    private final NotaRepository repository;

    public List<Nota> listarTodas() {
        return listar(null, null);
    }

    public List<Nota> listar(String busca, Long tipoId) {
        return repository.buscar(normalizar(busca), tipoId);
    }

    private String normalizar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }

    public Nota buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nota não encontrada: " + id));
    }

    public void salvar(Nota nota) {
        repository.save(nota);
    }

    public void excluir(Long id) {
        repository.deleteById(id);
    }
}