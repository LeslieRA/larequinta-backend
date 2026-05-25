package com.larequinta.controller;

import com.larequinta.dto.request.PaqueteRequest;
import com.larequinta.dto.response.PaqueteResponse;
import com.larequinta.entity.Paquete;
import com.larequinta.service.PaqueteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/paquetes")
@RequiredArgsConstructor
public class PaqueteController {

    private final PaqueteService paqueteService;

    @GetMapping
    public ResponseEntity<List<PaqueteResponse>> getAll() {
        return ResponseEntity.ok(paqueteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaqueteResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(paqueteService.findById(id));
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<PaqueteResponse>> getByTipo(
            @PathVariable Paquete.TipoPaquete tipo) {
        return ResponseEntity.ok(paqueteService.findByTipo(tipo));
    }

    @PostMapping
    public ResponseEntity<PaqueteResponse> create(@RequestBody @Valid PaqueteRequest request) {
        PaqueteResponse created = paqueteService.create(request);
        URI location = URI.create("/api/paquetes/" + created.getIdPaquete());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaqueteResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid PaqueteRequest request) {
        return ResponseEntity.ok(paqueteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        paqueteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}