package com.example.nota.service;

import com.example.nota.model.TipoNota;
import com.example.nota.repository.NotaRepository;
import com.example.nota.repository.TipoNotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoNotaService {

    private final TipoNotaRepository repository;
    private final NotaRepository notaRepository;

    public List<TipoNota> listarTodos() {
        return repository.findAll();
    }

    public List<TipoNota> listar(String busca) {
        if (busca == null || busca.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNomeContainingIgnoreCase(busca.trim());
    }

    public TipoNota buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de nota não encontrado: " + id));
    }

    public void salvar(TipoNota tipo) {
        repository.save(tipo);
    }

    public void excluir(Long id) {
        if (notaRepository.existsByTipoNotaId(id)) {
            throw new IllegalStateException("Não é possível excluir: existem notas vinculadas a este tipo.");
        }
        repository.deleteById(id);
    }
}