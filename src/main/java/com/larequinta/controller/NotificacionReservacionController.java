package com.larequinta.controller;

import com.larequinta.entity.NotificacionReservacion;
import com.larequinta.repository.NotificacionReservacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notificaciones-reservacion")
@RequiredArgsConstructor
public class NotificacionReservacionController {

    private final NotificacionReservacionRepository repository;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getNoLeidas() {
        return ResponseEntity.ok(
            repository.findByLeidaFalseOrderByFechaDesc()
                .stream()
                .map(n -> Map.<String, Object>of(
                    "idNotificacion",  n.getIdNotificacion(),
                    "idReservacion",   n.getReservacion().getIdReservacion(),
                    "nombreCliente",   n.getReservacion().getCliente().getNombre(),
                    "tipo",            n.getTipo().name(),
                    "mensaje",         n.getMensaje(),
                    "leida",           n.getLeida(),
                    "fecha",           n.getFecha().toString()
                ))
                .toList()
        );
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> count() {
        return ResponseEntity.ok(Map.of("count", repository.countByLeidaFalse()));
    }

    @PatchMapping("/{id}/leer")
    public ResponseEntity<Void> marcarLeida(@PathVariable Integer id) {
        repository.findById(id).ifPresent(n -> {
            n.setLeida(true);
            repository.save(n);
        });
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/leer-todas")
    public ResponseEntity<Void> marcarTodasLeidas() {
        repository.findByLeidaFalseOrderByFechaDesc().forEach(n -> {
            n.setLeida(true);
            repository.save(n);
        });
        return ResponseEntity.noContent().build();
    }
}