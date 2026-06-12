package com.example.nota.repository;

import com.example.nota.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotaRepository extends JpaRepository<Nota, Long> {

    boolean existsByTipoNotaId(Long tipoNotaId);

    @Query("""
            SELECT n FROM Nota n
            WHERE (:busca IS NULL OR LOWER(n.titulo) LIKE LOWER(CONCAT('%', :busca, '%')))
              AND (:tipoId IS NULL OR n.tipoNota.id = :tipoId)
            ORDER BY n.dataCriacao DESC
            """)
    List<Nota> buscar(@Param("busca") String busca, @Param("tipoId") Long tipoId);
}