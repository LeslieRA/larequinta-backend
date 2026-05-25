package com.larequinta.controller;

import com.larequinta.dto.request.MenuRequest;
import com.larequinta.dto.response.MenuResponse;
import com.larequinta.entity.MenuTipo;
import com.larequinta.service.MenuService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping
    public ResponseEntity<List<MenuResponse>> getAll() {
        return ResponseEntity.ok(menuService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(menuService.findById(id));
    }

    // GET /api/menu/tipo/salon
    // GET /api/menu/tipo/catering
    // GET /api/menu/tipo/restaurante
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<MenuResponse>> getByTipo(
            @PathVariable MenuTipo.TipoReservacion tipo) {
        return ResponseEntity.ok(menuService.findByTipo(tipo));
    }

    @PostMapping
    public ResponseEntity<MenuResponse> create(@RequestBody @Valid MenuRequest request) {
        MenuResponse created = menuService.create(request);
        URI location = URI.create("/api/menu/" + created.getIdMenu());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid MenuRequest request) {
        return ResponseEntity.ok(menuService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        menuService.delete(id);
        return ResponseEntity.noContent().build();
    }
}