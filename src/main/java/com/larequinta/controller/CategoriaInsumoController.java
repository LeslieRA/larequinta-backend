package com.larequinta.controller;

import com.larequinta.dto.request.CategoriaMenuRequest;
import com.larequinta.dto.response.CategoriaMenuResponse;
import com.larequinta.entity.CategoriaInsumo;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.repository.CategoriaInsumoRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/categorias-insumo")
@RequiredArgsConstructor
public class CategoriaInsumoController {

    private final CategoriaInsumoRepository repository;

    @GetMapping
    public ResponseEntity<List<CategoriaInsumo>> getAll() {
        return ResponseEntity.ok(repository.findByEliminadoFalse());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaInsumo> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaInsumo", id)));
    }

    @PostMapping
    public ResponseEntity<CategoriaInsumo> create(@RequestBody @Valid CategoriaInsumo body) {
        body.setEliminado(false); // ← forzar eliminado=false
        CategoriaInsumo saved = repository.save(body);
        return ResponseEntity.created(URI.create("/api/categorias-insumo/" + saved.getIdCatInsumo()))
                .body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaInsumo> update(
            @PathVariable Integer id, @RequestBody CategoriaInsumo body) {
        CategoriaInsumo existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaInsumo", id));
        existing.setNombre(body.getNombre());
        existing.setDescripcion(body.getDescripcion());
        return ResponseEntity.ok(repository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        CategoriaInsumo cat = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaInsumo", id));
        cat.setEliminado(true);
        repository.save(cat);
        return ResponseEntity.noContent().build();
    }
}