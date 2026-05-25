package com.larequinta.controller;

import com.larequinta.dto.request.ZonaRequest;
import com.larequinta.dto.response.ZonaResponse;
import com.larequinta.entity.Zona;
import com.larequinta.service.ZonaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/zonas")
@RequiredArgsConstructor
public class ZonaController {

    private final ZonaService zonaService;

    @GetMapping
    public ResponseEntity<List<ZonaResponse>> getAll() {
        return ResponseEntity.ok(zonaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ZonaResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(zonaService.findById(id));
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<ZonaResponse>> getByTipo(@PathVariable Zona.TipoZona tipo) {
        return ResponseEntity.ok(zonaService.findByTipo(tipo));
    }

    @PostMapping
    public ResponseEntity<ZonaResponse> create(@RequestBody @Valid ZonaRequest request) {
        ZonaResponse created = zonaService.create(request);
        URI location = URI.create("/api/zonas/" + created.getIdZona());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ZonaResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid ZonaRequest request) {
        return ResponseEntity.ok(zonaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        zonaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}