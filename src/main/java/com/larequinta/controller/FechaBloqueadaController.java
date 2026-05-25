package com.larequinta.controller;

import com.larequinta.entity.FechaBloqueada;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.repository.FechaBloqueadaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/fechas-bloqueadas")
@RequiredArgsConstructor
public class FechaBloqueadaController {

    private final FechaBloqueadaRepository repository;

    @GetMapping
    public ResponseEntity<List<FechaBloqueada>> getAll() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    public ResponseEntity<FechaBloqueada> create(@RequestBody FechaBloqueada body) {
        FechaBloqueada saved = repository.save(body);
        return ResponseEntity.created(
            URI.create("/api/fechas-bloqueadas/" + saved.getIdBloqueo()))
            .body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!repository.existsById(id))
            throw new ResourceNotFoundException("FechaBloqueada", id);
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}