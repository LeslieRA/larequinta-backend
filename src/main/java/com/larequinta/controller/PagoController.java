package com.larequinta.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.larequinta.dto.request.PagoRequest;
import com.larequinta.dto.response.PagoResponse;
import com.larequinta.entity.Pago;
import com.larequinta.entity.Reservacion;
import com.larequinta.repository.NotificacionReservacionRepository;
import com.larequinta.repository.PagoRepository;
import com.larequinta.repository.ReservacionRepository;
import com.larequinta.service.PagoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;
    private final PagoRepository        pagoRepository;
    private final ReservacionRepository  reservacionRepository;
    private final NotificacionReservacionRepository notifReservacionRepository;
    

    // El admin busca el pago por el código que mostró el cliente
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<PagoResponse> getByCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(pagoService.findByCodigo(codigo));
    }

    @GetMapping("/reservacion/{idReservacion}")
    public ResponseEntity<PagoResponse> getByReservacion(
            @PathVariable Integer idReservacion) {
        return ResponseEntity.ok(pagoService.findByReservacion(idReservacion));
    }

    // El admin registra el cobro
    @PutMapping("/pagar")
    public ResponseEntity<PagoResponse> registrarPago(
            @RequestBody @Valid PagoRequest request) {
        return ResponseEntity.ok(pagoService.registrarPago(request));
    }

    // Lista pagos vencidos para que el admin los revise
    @GetMapping("/vencidos")
    public ResponseEntity<List<PagoResponse>> getVencidos() {
        return ResponseEntity.ok(pagoService.findVencidos());
    }
    
 // ── Endpoint 1: pagos pendientes para el cajero ──────────
    @GetMapping("/pendientes")
    public ResponseEntity<?> getPendientes() {
        return ResponseEntity.ok(
            pagoRepository.findByEstado(Pago.EstadoPago.pendiente)
                .stream()
                .map(p -> Map.of(
                    "idPago",          p.getIdPago(),
                    "idReservacion",   p.getReservacion().getIdReservacion(),
                    "codigoPago",      p.getCodigoPago(),
                    "nombreCliente",   p.getReservacion().getCliente().getNombre(),
                    "tipoReservacion", p.getReservacion().getClass().getSimpleName()
                                        .replace("Reservacion","").toLowerCase(),
                    "monto",           p.getMonto(),
                    "fechaLimite",     p.getFechaLimite() != null
                                        ? p.getFechaLimite().toString() : ""
                ))
                .toList()
        );
    }

    // ── Endpoint 2: registrar cobro del cajero ───────────────
    @PatchMapping("/{id}/registrar")
    public ResponseEntity<?> registrarCobro(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> body) {

        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new com.larequinta.exception
                    .ResourceNotFoundException("Pago", id));

        Reservacion r = pago.getReservacion();

        // Aplicar descuento
        if (body.containsKey("descuentoPorcentaje")) {
            BigDecimal desc = new BigDecimal(body.get("descuentoPorcentaje").toString());
            if (desc.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal factor = BigDecimal.ONE.subtract(
                    desc.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
                BigDecimal nuevoMonto = pago.getMonto()
                    .multiply(factor).setScale(2, RoundingMode.HALF_UP);
                pago.setMonto(nuevoMonto);
                r.setPrecioTotal(nuevoMonto);
            }
        }

        pago.setEstado(Pago.EstadoPago.pagado);
        pago.setFechaPago(LocalDateTime.now());
        if (body.containsKey("registradoPor"))
            pago.setRegistradoPor(body.get("registradoPor").toString());
        if (body.containsKey("notasPago"))
            pago.setNotasPago(body.get("notasPago").toString());

        pagoRepository.save(pago);

        r.setEstado(Reservacion.EstadoReservacion.confirmada);
        reservacionRepository.save(r);

        // ← Notificación ANTES del return
        notifReservacionRepository.save(
            com.larequinta.entity.NotificacionReservacion.builder()
                .reservacion(r)
                .tipo(com.larequinta.entity.NotificacionReservacion.TipoNotificacion.pagada)
                .mensaje("Pago confirmado — " + r.getCliente().getNombre() +
                         " · Reservación #" + r.getIdReservacion() +
                         " · $" + pago.getMonto())
                .leida(false)
                .fecha(LocalDateTime.now())
                .build()
        );

        return ResponseEntity.ok(Map.of(
            "mensaje",       "Pago registrado exitosamente",
            "idPago",        pago.getIdPago(),
            "montoFinal",    pago.getMonto(),
            "estadoPago",    pago.getEstado().name(),
            "estadoReserva", r.getEstado().name()
        ));
    
        
        
    }
}