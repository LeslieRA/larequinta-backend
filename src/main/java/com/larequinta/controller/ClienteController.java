package com.larequinta.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.larequinta.dto.request.ClienteRequest;
import com.larequinta.dto.response.ClienteResponse;
import com.larequinta.repository.ClienteRepository;
import com.larequinta.service.ClienteService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;
    private final ClienteRepository clienteRepository;

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> getAll() {
        return ResponseEntity.ok(clienteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(clienteService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ClienteResponse> create(@RequestBody @Valid ClienteRequest request) {
        ClienteResponse created = clienteService.create(request);
        URI location = URI.create("/api/clientes/" + created.getIdCliente());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> update(
            @PathVariable Integer id,
            @RequestBody @Valid ClienteRequest request) {
        return ResponseEntity.ok(clienteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        clienteService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorCorreo(@RequestParam String correo) {
        return clienteRepository.findByCorreo(correo)
                .map(c -> ResponseEntity.ok(Map.of(
                    "encontrado", true,
                    "idCliente",  c.getIdCliente(),
                    "nombre",     c.getNombre(),
                    "telefono",   c.getTelefono(),
                    "correo",     c.getCorreo(),
                    "notas",      c.getNotas() != null ? c.getNotas() : ""
                )))
                .orElse(ResponseEntity.ok(Map.of("encontrado", false)));
    }
}