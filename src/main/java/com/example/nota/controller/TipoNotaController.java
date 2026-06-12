package com.example.nota.controller;

import com.example.nota.model.TipoNota;
import com.example.nota.service.TipoNotaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class TipoNotaController {

    private final TipoNotaService service;

    // ---------- MVC (Thymeleaf) ----------

    @GetMapping("/tipos")
    public String listar(@RequestParam(required = false) String busca, Model model) {
        model.addAttribute("tipos", service.listar(busca));
        model.addAttribute("busca", busca);
        return "tipos/lista";
    }

    @GetMapping("/tipos/novo")
    public String novo(Model model) {
        model.addAttribute("tipo", new TipoNota());
        return "tipos/formulario";
    }

    @GetMapping("/tipos/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("tipo", service.buscarPorId(id));
        return "tipos/formulario";
    }

    @PostMapping("/tipos/salvar")
    public String salvar(@ModelAttribute TipoNota tipo) {
        service.salvar(tipo);
        return "redirect:/tipos";
    }

    @GetMapping("/tipos/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.excluir(id);
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/tipos";
    }

    // ---------- REST (JSON) ----------

    @GetMapping("/api/tipos")
    @ResponseBody
    public List<TipoNota> apiListar() {
        return service.listarTodos();
    }

    @GetMapping("/api/tipos/{id}")
    @ResponseBody
    public ResponseEntity<TipoNota> apiBuscar(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(service.buscarPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/api/tipos")
    @ResponseBody
    public ResponseEntity<TipoNota> apiCriar(@RequestBody TipoNota tipo) {
        service.salvar(tipo);
        return ResponseEntity.status(HttpStatus.CREATED).body(tipo);
    }

    @PutMapping("/api/tipos/{id}")
    @ResponseBody
    public ResponseEntity<TipoNota> apiAtualizar(@PathVariable Long id, @RequestBody TipoNota tipo) {
        try {
            service.buscarPorId(id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
        tipo.setId(id);
        service.salvar(tipo);
        return ResponseEntity.ok(tipo);
    }

    @DeleteMapping("/api/tipos/{id}")
    @ResponseBody
    public ResponseEntity<Object> apiExcluir(@PathVariable Long id) {
        try {
            service.excluir(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
