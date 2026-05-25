package com.larequinta.controller;

import com.larequinta.dto.request.RangoRequest;
import com.larequinta.dto.response.RangoResponse;
import com.larequinta.entity.RangoPersonas;
import com.larequinta.entity.Zona;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.repository.RangoPersonasRepository;
import com.larequinta.repository.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rangos")
@RequiredArgsConstructor
public class RangoPersonasController {

    private final RangoPersonasRepository rangoRepository;
    private final ZonaRepository          zonaRepository;

    @GetMapping
    public ResponseEntity<List<RangoResponse>> getAll() {
        return ResponseEntity.ok(
            rangoRepository.findByActivoTrueOrderByPersonasMinAsc()
                .stream().map(this::toResponse).toList()
        );
    }

    @GetMapping("/para/{personas}")
    public ResponseEntity<List<RangoResponse>> getRangosParaPersonas(
            @PathVariable Integer personas) {
        return ResponseEntity.ok(
            rangoRepository.findRangosParaPersonas(personas)
                .stream().map(this::toResponse).toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<RangoResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(toResponse(rangoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rango", id))));
    }

    @PostMapping
    public ResponseEntity<RangoResponse> crear(@RequestBody RangoRequest req) {
        RangoPersonas rango = RangoPersonas.builder()
            .nombre(req.getNombre())
            .personasMin(req.getPersonasMin())
            .personasMax(req.getPersonasMax())
            .precio(req.getPrecio())
            .activo(req.getActivo() != null ? req.getActivo() : true)
            .build();

        if (req.getIdZonas() != null) {
            List<Zona> zonas = zonaRepository.findAllById(req.getIdZonas());
            rango.setZonas(zonas);
        }

        return ResponseEntity.ok(toResponse(rangoRepository.save(rango)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RangoResponse> actualizar(
            @PathVariable Integer id, @RequestBody RangoRequest req) {

        RangoPersonas rango = rangoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rango", id));

        if (req.getNombre()     != null) rango.setNombre(req.getNombre());
        if (req.getPersonasMin()!= null) rango.setPersonasMin(req.getPersonasMin());
        if (req.getPersonasMax()!= null) rango.setPersonasMax(req.getPersonasMax());
        if (req.getPrecio()     != null) rango.setPrecio(req.getPrecio());
        if (req.getActivo()     != null) rango.setActivo(req.getActivo());

        if (req.getIdZonas() != null) {
            List<Zona> zonas = zonaRepository.findAllById(req.getIdZonas());
            rango.setZonas(zonas);
        }

        return ResponseEntity.ok(toResponse(rangoRepository.save(rango)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        RangoPersonas rango = rangoRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Rango", id));
        rango.setActivo(false);
        rangoRepository.save(rango);
        return ResponseEntity.noContent().build();
    }

    private RangoResponse toResponse(RangoPersonas r) {
        return RangoResponse.builder()
            .idRango(r.getIdRango())
            .nombre(r.getNombre())
            .personasMin(r.getPersonasMin())
            .personasMax(r.getPersonasMax())
            .precio(r.getPrecio())
            .activo(r.getActivo())
            .zonas(r.getZonas().stream().map(z ->
                RangoResponse.ZonaInfo.builder()
                    .idZona(z.getIdZona())
                    .nombre(z.getNombre())
                    .capacidad(z.getCapacidad())
                    .imagen(z.getImagen())
                    .build()
            ).toList())
            .build();
    }
}