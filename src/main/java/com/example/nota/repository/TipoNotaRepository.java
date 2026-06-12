package com.example.nota.repository;

import com.example.nota.model.TipoNota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TipoNotaRepository extends JpaRepository<TipoNota, Long> {
    boolean existsByNome(String nome);

    List<TipoNota> findByNomeContainingIgnoreCase(String nome);
}