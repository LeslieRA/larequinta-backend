package com.larequinta.controller;

import java.net.URI;
import java.util.HashMap;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.larequinta.dto.request.AutorizacionRequest;
import com.larequinta.dto.request.ReservacionCateringRequest;
import com.larequinta.dto.request.ReservacionRestauranteRequest;
import com.larequinta.dto.request.ReservacionSalonRequest;
import com.larequinta.dto.response.ReservacionResponse;
import com.larequinta.dto.response.ReservaModificadaResponse;
import com.larequinta.entity.Reservacion;
import com.larequinta.repository.ReservaModificadaRepository;
import com.larequinta.service.ReservacionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reservaciones")
@RequiredArgsConstructor
public class ReservacionController {

    private final ReservacionService          reservacionService;
    private final ReservaModificadaRepository reservaModificadaRepository;

    @GetMapping
    public ResponseEntity<List<ReservacionResponse>> getAll() {
        return ResponseEntity.ok(reservacionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservacionResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(reservacionService.findById(id));
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<ReservacionResponse>> getByCliente(
            @PathVariable Integer idCliente) {
        return ResponseEntity.ok(reservacionService.findByCliente(idCliente));
    }

    @PostMapping("/salon")
    public ResponseEntity<ReservacionResponse> crearSalon(
            @RequestBody @Valid ReservacionSalonRequest request) {
        ReservacionResponse created = reservacionService.crearSalon(request);
        URI location = URI.create("/api/reservaciones/" + created.getIdReservacion());
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/catering")
    public ResponseEntity<ReservacionResponse> crearCatering(
            @RequestBody @Valid ReservacionCateringRequest request) {
        ReservacionResponse created = reservacionService.crearCatering(request);
        URI location = URI.create("/api/reservaciones/" + created.getIdReservacion());
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/restaurante")
    public ResponseEntity<ReservacionResponse> crearRestaurante(
            @RequestBody @Valid ReservacionRestauranteRequest request) {
        ReservacionResponse created = reservacionService.crearRestaurante(request);
        URI location = URI.create("/api/reservaciones/" + created.getIdReservacion());
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ReservacionResponse> cambiarEstado(
            @PathVariable Integer id,
            @RequestParam Reservacion.EstadoReservacion estado) {
        return ResponseEntity.ok(reservacionService.cambiarEstado(id, estado));
    }

    @PatchMapping("/{id}/autorizar")
    public ResponseEntity<ReservacionResponse> autorizar(
            @PathVariable Integer id,
            @RequestBody AutorizacionRequest request) {
        return ResponseEntity.ok(reservacionService.autorizar(id, request));
    }

    @GetMapping("/{id}/modificaciones")
    public ResponseEntity<List<ReservaModificadaResponse>> getModificaciones(
            @PathVariable Integer id) {
        List<ReservaModificadaResponse> resultado = reservaModificadaRepository
            .findByReservacion_IdReservacionOrderByFechaModificacionDesc(id)
            .stream()
            .map(m -> ReservaModificadaResponse.builder()
                .idReservaModificada(m.getIdReservaModificada())
                .idReservacion(id)
                .precioAnterior(m.getPrecioAnterior())
                .descuentoAplicado(m.getDescuentoAplicado())
                .motivo(m.getMotivo())
                .autorizadoPor(m.getAutorizadoPor())
                .fechaModificacion(m.getFechaModificacion().toString())
                .build())
            .toList();
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/calendario")
    public ResponseEntity<List<HashMap<String, Object>>> getCalendario() {
        return ResponseEntity.ok(
            reservacionService.findAll().stream()
                .filter(r -> !"cancelada".equals(r.getEstado()))
                .map(r -> {
                    var map = new HashMap<String, Object>();

                    // ── Campos base ────────────────────────────────────
                    map.put("idReservacion", r.getIdReservacion());
                    map.put("nombreCliente", r.getNombreCliente());
                    map.put("tipo",          r.getTipo());
                    map.put("fecha",         r.getFecha());
                    map.put("estado",        r.getEstado());
                    map.put("noPersonas",    r.getNoPersonas());
                    map.put("precioTotal",   r.getPrecioTotal());
                    // ── Pago (mapeado campo por campo para evitar HibernateProxy) ──
                    if (r.getPago() != null) {
                        var pg = r.getPago();
                        var pagoMap = new HashMap<String, Object>();
                        pagoMap.put("idPago",          pg.getIdPago());
                        pagoMap.put("codigoPago",      pg.getCodigoPago());
                        pagoMap.put("monto",           pg.getMonto());
                        pagoMap.put("estado",          pg.getEstado());
                        pagoMap.put("fechaGeneracion", pg.getFechaGeneracion());
                        pagoMap.put("fechaLimite",     pg.getFechaLimite());
                        pagoMap.put("fechaPago",       pg.getFechaPago());
                        pagoMap.put("registradoPor",   pg.getRegistradoPor());
                        pagoMap.put("notasPago",       pg.getNotasPago());
                        map.put("pago", pagoMap);
                    } else {
                        map.put("pago", null);
                    }

                    // ── Platillos (List<PlatilloResponse>) ─────────────
                    if (r.getPlatillos() != null) {
                        map.put("platillos", r.getPlatillos().stream()
                            .map(p -> {
                                var pm = new HashMap<String, Object>();
                                pm.put("nombrePlatillo", p.getNombrePlatillo());
                                pm.put("cantidad",       p.getCantidad());
                                pm.put("precioUnitario", p.getPrecioUnitario());
                                pm.put("subtotal",       p.getSubtotal());
                                return pm;
                            }).toList());
                    } else {
                        map.put("platillos", List.of());
                    }

                    // ── Insumos (List<InsumoResponse>) ────────────────────
                    if (r.getInsumos() != null && !r.getInsumos().isEmpty()) {
                        map.put("insumos", r.getInsumos().stream()
                            .map(i -> {
                                var im = new HashMap<String, Object>();
                                im.put("nombre",         i.getNombre());
                                im.put("cantidad",       i.getCantidad());
                                im.put("precioUnitario", i.getPrecioUnitario());
                                im.put("subtotal",       i.getSubtotal());
                                im.put("imagen",         i.getImagen());
                                return im;
                            }).toList());
                    } else {
                        map.put("insumos", List.of());
                    }

                    // ── Salón (DatosSalonResponse) ─────────────────────
                    // Solo usa getters que existen en DatosSalonResponse
                    if (r.getSalon() != null) {
                        var s = r.getSalon();
                        map.put("horaInicio",      s.getHoraInicio());
                        map.put("horaFin",         s.getHoraFin());
                        map.put("duracionHoras",   s.getDuracionHoras());
                        map.put("zona",            s.getNombreZona());
                        map.put("subtotalZona",    s.getSubtotalZona());
                        map.put("subtotalPaquete", s.getSubtotalPaquete());
                        map.put("subtotalMenu",    s.getSubtotalMenu());

                    // ── Catering (DatosCateringResponse) ──────────────
                    } else if (r.getCatering() != null) {
                        var c = r.getCatering();
                        map.put("horaInicio",      c.getHoraInicio());
                        map.put("horaFin",         c.getHoraFin());
                        map.put("duracionHoras",   c.getDuracionHoras());
                        map.put("lugar",           c.getLugar());
                        map.put("subtotalBase",    c.getSubtotalBase());
                        map.put("subtotalPaquete", c.getSubtotalPaquete());
                        map.put("subtotalMenu",    c.getSubtotalMenu());

                    // ── Restaurante (DatosRestauranteResponse) ─────────
                    } else if (r.getRestaurante() != null) {
                        var re = r.getRestaurante();
                        map.put("horaInicio",   re.getHoraLlegada());
                        map.put("subtotalMenu", re.getSubtotalMenu());
                    }

                    return map;
                })
                .toList()
        );
    }
}