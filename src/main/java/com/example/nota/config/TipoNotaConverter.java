package com.example.nota.config;

import com.example.nota.model.TipoNota;
import com.example.nota.repository.TipoNotaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TipoNotaConverter implements Converter<String, TipoNota> {

    private final TipoNotaRepository repository;

    @Override
    public TipoNota convert(String id) {

        if (id == null || id.isBlank())
            return null;

        return repository.findById(Long.valueOf(id)).orElse(null);
    }
}