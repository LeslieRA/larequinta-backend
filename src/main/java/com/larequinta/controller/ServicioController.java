package com.larequinta.controller;

import com.larequinta.entity.Servicio;
import com.larequinta.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/servicios")
@RequiredArgsConstructor
public class ServicioController {

    private final ServicioRepository servicioRepository;

    @GetMapping
    public ResponseEntity<List<Servicio>> getAll() {
        return ResponseEntity.ok(
            servicioRepository.findByEliminadoFalseOrderByNombre()
        );
    }

    @PostMapping
    public ResponseEntity<Servicio> crear(@RequestBody Map<String, String> body) {
        String nombre = body.get("nombre");
        if (nombre == null || nombre.isBlank())
            return ResponseEntity.badRequest().build();

        Servicio s = Servicio.builder()
                .nombre(nombre.trim())
                .descripcion(body.getOrDefault("descripcion", null))
                .icono(null)
                .eliminado(false)
                .build();
        return ResponseEntity.ok(servicioRepository.save(s));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Servicio> actualizar(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        return servicioRepository.findById(id)
            .filter(s -> !s.getEliminado())
            .map(s -> {
                if (body.containsKey("nombre") && !body.get("nombre").isBlank())
                    s.setNombre(body.get("nombre").trim());
                if (body.containsKey("descripcion"))
                    s.setDescripcion(body.get("descripcion"));
                return ResponseEntity.ok(servicioRepository.save(s));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        servicioRepository.findById(id).ifPresent(s -> {
            s.setEliminado(true);
            servicioRepository.save(s);
        });
        return ResponseEntity.noContent().build();
    }
}