package com.larequinta.controller;

import com.larequinta.dto.request.CategoriaMenuRequest;
import com.larequinta.dto.response.CategoriaMenuResponse;
import com.larequinta.service.CategoriaMenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/categorias-menu")
@RequiredArgsConstructor
public class CategoriaMenuController {

    private final CategoriaMenuService categoriaMenuService;

    @GetMapping
    public ResponseEntity<List<CategoriaMenuResponse>> getAll() {
        return ResponseEntity.ok(categoriaMenuService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaMenuResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(categoriaMenuService.findById(id));
    }

    @PostMapping
    public ResponseEntity<CategoriaMenuResponse> create(
            @RequestBody @Valid CategoriaMenuRequest request) {
        CategoriaMenuResponse created = categoriaMenuService.create(request);
        URI location = URI.create("/api/categorias-menu/" + created.getIdCategoria());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaMenuResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid CategoriaMenuRequest request) {
        return ResponseEntity.ok(categoriaMenuService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        categoriaMenuService.delete(id);
        return ResponseEntity.noContent().build();
    }
}