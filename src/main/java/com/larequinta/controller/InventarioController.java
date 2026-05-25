package com.larequinta.controller;

import com.larequinta.dto.request.*;
import com.larequinta.dto.response.*;
import com.larequinta.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventario")
@RequiredArgsConstructor
public class InventarioController {

    private final InventarioService inventarioService;

    // ── Productos ────────────────────────────────────────────
    @GetMapping("/productos")
    public ResponseEntity<List<ProductoResponse>> getProductos() {
        return ResponseEntity.ok(inventarioService.findAllProductos());
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoResponse> getProducto(@PathVariable Integer id) {
        return ResponseEntity.ok(inventarioService.findProductoById(id));
    }

    @PostMapping("/productos")
    public ResponseEntity<ProductoResponse> crearProducto(@RequestBody ProductoRequest req) {
        return ResponseEntity.ok(inventarioService.crearProducto(req));
    }

    @PutMapping("/productos/{id}")
    public ResponseEntity<ProductoResponse> actualizarProducto(
            @PathVariable Integer id, @RequestBody ProductoRequest req) {
        return ResponseEntity.ok(inventarioService.actualizarProducto(id, req));
    }

    @DeleteMapping("/productos/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Integer id) {
        inventarioService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/productos/{id}/stock")
    public ResponseEntity<ProductoResponse> ajustarStock(
            @PathVariable Integer id,
            @RequestBody Map<String, Object> body) {
        BigDecimal cantidad = new BigDecimal(body.get("cantidad").toString());
        String motivo  = (String) body.getOrDefault("motivo", "Ajuste manual");
        String usuario = (String) body.getOrDefault("usuario", "Admin");
        return ResponseEntity.ok(inventarioService.ajustarStock(id, cantidad, motivo, usuario));
    }
    @PatchMapping("/productos/{id}/suspender")
    public ResponseEntity<Void> suspenderProducto(@PathVariable Integer id) {
        inventarioService.eliminarProducto(id); // reutiliza el soft delete
        return ResponseEntity.noContent().build();
    }

    // ── Pedidos ──────────────────────────────────────────────
    @GetMapping("/pedidos/hoy")
    public ResponseEntity<List<PedidoResponse>> getPedidosHoy() {
        return ResponseEntity.ok(inventarioService.findPedidosHoy());
    }

    @GetMapping("/pedidos/abiertos")
    public ResponseEntity<List<PedidoResponse>> getPedidosAbiertos() {
        return ResponseEntity.ok(inventarioService.findPedidosAbiertos());
    }

    @GetMapping("/pedidos/{id}")
    public ResponseEntity<PedidoResponse> getPedido(@PathVariable Integer id) {
        return ResponseEntity.ok(inventarioService.findPedidoById(id));
    }

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoResponse> crearPedido(@RequestBody PedidoRequest req) {
        return ResponseEntity.ok(inventarioService.crearPedido(req));
    }

    @PatchMapping("/pedidos/{id}/cerrar")
    public ResponseEntity<PedidoResponse> cerrarPedido(@PathVariable Integer id) {
        return ResponseEntity.ok(inventarioService.cerrarPedido(id));
    }

    @PatchMapping("/pedidos/{id}/cancelar")
    public ResponseEntity<PedidoResponse> cancelarPedido(@PathVariable Integer id) {
        return ResponseEntity.ok(inventarioService.cancelarPedido(id));
    }

    // ── Alertas ──────────────────────────────────────────────
    @GetMapping("/alertas")
    public ResponseEntity<List<AlertaResponse>> getAlertas() {
        return ResponseEntity.ok(inventarioService.findAlertasNoLeidas());
    }

    @GetMapping("/alertas/count")
    public ResponseEntity<Map<String, Long>> countAlertas() {
        return ResponseEntity.ok(Map.of("count", inventarioService.countAlertasNoLeidas()));
    }

    @PatchMapping("/alertas/{id}/leer")
    public ResponseEntity<Void> marcarLeida(@PathVariable Integer id) {
        inventarioService.marcarAlertaLeida(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/alertas/leer-todas")
    public ResponseEntity<Void> marcarTodasLeidas() {
        inventarioService.marcarTodasLeidas();
        return ResponseEntity.noContent().build();
    }
}