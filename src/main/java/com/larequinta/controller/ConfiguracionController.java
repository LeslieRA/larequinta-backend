package com.larequinta.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/configuracion")
public class ConfiguracionController {

    // En memoria por ahora — puedes migrar a BD después
    private static final Map<String, Object> config = new ConcurrentHashMap<>(Map.of(
        "duracionMinimaHoras", 5,
        "minimaPersonasSalon", 10
    ));

    @GetMapping
    public ResponseEntity<Map<String, Object>> getConfig() {
        return ResponseEntity.ok(config);
    }

    @PutMapping
    public ResponseEntity<Map<String, Object>> updateConfig(
            @RequestBody Map<String, Object> updates) {
        config.putAll(updates);
        return ResponseEntity.ok(config);
    }
}