package com.larequinta.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.larequinta.dto.request.InsumoRequest;
import com.larequinta.dto.response.InsumoResponse;
import com.larequinta.entity.CategoriaInsumo;
import com.larequinta.entity.Insumo;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.repository.CategoriaInsumoRepository;
import com.larequinta.repository.InsumoRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/insumos")
@RequiredArgsConstructor
public class InsumoController {

    private final InsumoRepository insumoRepository;
    private final CategoriaInsumoRepository categoriaRepository;

    @GetMapping
    public ResponseEntity<List<InsumoResponse>> getAll() {
        return ResponseEntity.ok(
            insumoRepository.findByEliminadoFalse()
                .stream().map(this::toResponse).toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<InsumoResponse> getById(@PathVariable Integer id) {
        Insumo insumo = insumoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo", id));
        return ResponseEntity.ok(toResponse(insumo));
    }

    @PostMapping
    public ResponseEntity<InsumoResponse> create(@RequestBody @Valid InsumoRequest req) {
        CategoriaInsumo cat = categoriaRepository.findById(req.getIdCatInsumo())
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaInsumo", req.getIdCatInsumo()));
        Insumo nuevo = Insumo.builder()
                .categoriaInsumo(cat)
                .nombre(req.getNombre())
                .unidad(req.getUnidad())
                .precioUnitario(req.getPrecioUnitario())
                .descripcion(req.getDescripcion())
                .imagen(req.getImagen())
                .build();
        Insumo saved = insumoRepository.save(nuevo);
        return ResponseEntity.created(URI.create("/api/insumos/" + saved.getIdInsumo()))
                .body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InsumoResponse> update(
            @PathVariable Integer id, @RequestBody @Valid InsumoRequest req) {
        Insumo existing = insumoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo", id));
        CategoriaInsumo cat = categoriaRepository.findById(req.getIdCatInsumo())
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaInsumo", req.getIdCatInsumo()));
        existing.setCategoriaInsumo(cat);
        existing.setNombre(req.getNombre());
        existing.setUnidad(req.getUnidad());
        existing.setPrecioUnitario(req.getPrecioUnitario());
        existing.setDescripcion(req.getDescripcion());
        existing.setImagen(req.getImagen());
        return ResponseEntity.ok(toResponse(insumoRepository.save(existing)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Insumo insumo = insumoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Insumo", id));
        insumo.setEliminado(true);
        insumoRepository.save(insumo);
        return ResponseEntity.noContent().build();
    }

    private InsumoResponse toResponse(Insumo i) {
        return InsumoResponse.builder()
                .idInsumo(i.getIdInsumo())
                .idCatInsumo(i.getCategoriaInsumo().getIdCatInsumo())
                .nombreCategoria(i.getCategoriaInsumo().getNombre())
                .nombre(i.getNombre())
                .unidad(i.getUnidad())
                .precioUnitario(i.getPrecioUnitario())
                .descripcion(i.getDescripcion())
                .imagen(i.getImagen())
                .build();
    }
}