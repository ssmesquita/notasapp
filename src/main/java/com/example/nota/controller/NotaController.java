package com.example.nota.controller;

import com.example.nota.model.Nota;
import com.example.nota.service.NotaService;
import com.example.nota.service.TipoNotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class NotaController {

    private final NotaService service;
    private final TipoNotaService tipoNotaService;

    // ---------- MVC (Thymeleaf) ----------

    @GetMapping("/notas")
    public String listar(@RequestParam(required = false) String busca,
                         @RequestParam(required = false) Long tipoId,
                         Model model) {
        model.addAttribute("notas", service.listar(busca, tipoId));
        model.addAttribute("tiposNota", tipoNotaService.listarTodos());
        model.addAttribute("busca", busca);
        model.addAttribute("tipoId", tipoId);
        return "notas/lista";
    }

    @GetMapping("/notas/nova")
    public String nova(Model model) {
        model.addAttribute("nota", new Nota());
        model.addAttribute("tiposNota", tipoNotaService.listarTodos());
        return "notas/formulario";
    }

    @GetMapping("/notas/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("nota", service.buscarPorId(id));
        model.addAttribute("tiposNota", tipoNotaService.listarTodos());
        return "notas/formulario";
    }

    @PostMapping("/notas/salvar")
    public String salvar(@ModelAttribute Nota nota) {
        service.salvar(nota);
        return "redirect:/notas";
    }

    @GetMapping("/notas/excluir/{id}")
    public String excluir(@PathVariable Long id) {
        service.excluir(id);
        return "redirect:/notas";
    }

    // ---------- REST (JSON) ----------

    @GetMapping("/api/notas")
    @ResponseBody
    public List<Nota> apiListar() {
        return service.listarTodas();
    }

    @GetMapping("/api/notas/{id}")
    @ResponseBody
    public ResponseEntity<Nota> apiBuscar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.buscarPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/api/notas")
    @ResponseBody
    public ResponseEntity<Nota> apiCriar(@RequestBody Nota nota) {
        resolverTipoNota(nota);
        service.salvar(nota);
        return ResponseEntity.status(HttpStatus.CREATED).body(nota);
    }

    @PutMapping("/api/notas/{id}")
    @ResponseBody
    public ResponseEntity<Nota> apiAtualizar(@PathVariable Long id, @RequestBody Nota nota) {
        try {
            service.buscarPorId(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
        nota.setId(id);
        resolverTipoNota(nota);
        service.salvar(nota);
        return ResponseEntity.ok(nota);
    }

    @DeleteMapping("/api/notas/{id}")
    @ResponseBody
    public ResponseEntity<Void> apiExcluir(@PathVariable Long id) {
        try {
            service.buscarPorId(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private void resolverTipoNota(Nota nota) {
        if (nota.getTipoNota() != null && nota.getTipoNota().getId() != null) {
            nota.setTipoNota(tipoNotaService.buscarPorId(nota.getTipoNota().getId()));
        }
    }
}
