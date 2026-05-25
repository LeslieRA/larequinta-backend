package com.larequinta.service.impl;

import com.larequinta.dto.request.*;
import com.larequinta.dto.response.*;
import com.larequinta.entity.*;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.repository.*;
import com.larequinta.service.InventarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventarioServiceImpl implements InventarioService {

    private final ProductoRepository            productoRepository;
    private final PedidoRepository              pedidoRepository;
    private final MovimientoInventarioRepository movimientoRepository;
    private final AlertaStockRepository         alertaRepository;
    private final ReservacionRepository         reservacionRepository;
    private final CategoriaInsumoRepository     categoriaInsumoRepository;

    // ── Productos ───────────────────────────────────────────

    @Override
    public List<ProductoResponse> findAllProductos() {
        return productoRepository.findByEliminadoFalse()
                .stream().map(this::toProductoResponse).toList();
    }

    @Override
    public ProductoResponse findProductoById(Integer id) {
        return toProductoResponse(productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id)));
    }

    @Override
    @Transactional
    public ProductoResponse crearProducto(ProductoRequest req) {
        Producto p = Producto.builder()
                .nombre(req.getNombre())
                .descripcion(req.getDescripcion())
                .unidad(req.getUnidad() != null ? req.getUnidad() : "pieza")
                .stockActual(req.getStockActual() != null ? req.getStockActual() : BigDecimal.ZERO)
                .stockMinimo(req.getStockMinimo() != null ? req.getStockMinimo() : BigDecimal.valueOf(5))
                .precioUnitario(req.getPrecioUnitario() != null ? req.getPrecioUnitario() : BigDecimal.ZERO)
                .imagen(req.getImagen())
                .eliminado(false)
                .build();

        if (req.getIdCategoria() != null) {
            categoriaInsumoRepository.findById(req.getIdCategoria())
                    .ifPresent(p::setCategoria);
        }

        return toProductoResponse(productoRepository.save(p));
    }

    @Override
    @Transactional
    public ProductoResponse actualizarProducto(Integer id, ProductoRequest req) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        if (req.getNombre()        != null) p.setNombre(req.getNombre());
        if (req.getDescripcion()   != null) p.setDescripcion(req.getDescripcion());
        if (req.getUnidad()        != null) p.setUnidad(req.getUnidad());
        if (req.getStockMinimo()   != null) p.setStockMinimo(req.getStockMinimo());
        if (req.getPrecioUnitario()!= null) p.setPrecioUnitario(req.getPrecioUnitario());
        if (req.getImagen()        != null) p.setImagen(req.getImagen());
        if (req.getIdCategoria()   != null) {
            categoriaInsumoRepository.findById(req.getIdCategoria())
                    .ifPresent(p::setCategoria);
        }

        return toProductoResponse(productoRepository.save(p));
    }

    @Override
    @Transactional
    public void eliminarProducto(Integer id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));
        p.setEliminado(true);
        productoRepository.save(p);
    }

    @Override
    @Transactional
    public ProductoResponse ajustarStock(Integer id, BigDecimal cantidad,
            String motivo, String usuario) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", id));

        p.setStockActual(p.getStockActual().add(cantidad));
        productoRepository.save(p);

        MovimientoInventario mov = MovimientoInventario.builder()
                .producto(p)
                .tipo(cantidad.compareTo(BigDecimal.ZERO) >= 0
                    ? MovimientoInventario.TipoMovimiento.entrada
                    : MovimientoInventario.TipoMovimiento.ajuste)
                .cantidad(cantidad.abs())
                .motivo(motivo != null ? motivo : "Ajuste manual")
                .fecha(LocalDateTime.now())
                .usuario(usuario)
                .build();
        movimientoRepository.save(mov);

        verificarStockBajo(p);
        return toProductoResponse(p);
    }

    // ── Pedidos ─────────────────────────────────────────────

    @Override
    @Transactional
    public PedidoResponse crearPedido(PedidoRequest req) {
        Pedido pedido = Pedido.builder()
                .notas(req.getNotas())
                .estado(Pedido.EstadoPedido.abierto)
                .total(BigDecimal.ZERO)
                .build();

        if (req.getIdReservacion() != null) {
            reservacionRepository.findById(req.getIdReservacion())
                    .ifPresent(pedido::setReservacion);
        }

        pedido = pedidoRepository.save(pedido);
        final Pedido pedidoFinal = pedido;
        BigDecimal total = BigDecimal.ZERO;

        for (PedidoRequest.ProductoItem item : req.getProductos()) {
            Producto prod = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto", item.getIdProducto()));

            BigDecimal subtotal = prod.getPrecioUnitario().multiply(item.getCantidad());

            PedidoProducto pp = PedidoProducto.builder()
                    .pedido(pedidoFinal)
                    .producto(prod)
                    .cantidad(item.getCantidad())
                    .precioUnitario(prod.getPrecioUnitario())
                    .subtotal(subtotal)
                    .build();

            pedidoFinal.getProductos().add(pp);
            total = total.add(subtotal);

            // Descontar stock
            prod.setStockActual(prod.getStockActual().subtract(item.getCantidad()));
            productoRepository.save(prod);

            // Registrar movimiento
            movimientoRepository.save(MovimientoInventario.builder()
                    .producto(prod)
                    .tipo(MovimientoInventario.TipoMovimiento.salida)
                    .cantidad(item.getCantidad())
                    .motivo("Pedido #" + pedidoFinal.getIdPedido())
                    .pedido(pedidoFinal)
                    .fecha(LocalDateTime.now())
                    .usuario(req.getUsuario())
                    .build());

            // Verificar stock bajo
            verificarStockBajo(prod);
        }

        pedido.setTotal(total);
        pedido = pedidoRepository.save(pedido);
        return toPedidoResponse(pedido);
    }

    @Override
    public PedidoResponse findPedidoById(Integer id) {
        return toPedidoResponse(pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id)));
    }

    @Override
    public List<PedidoResponse> findPedidosHoy() {
        return pedidoRepository.findByFechaOrderByCreatedAtDesc(LocalDate.now())
                .stream().map(this::toPedidoResponse).toList();
    }

    @Override
    public List<PedidoResponse> findPedidosAbiertos() {
        return pedidoRepository.findByEstadoOrderByCreatedAtDesc(Pedido.EstadoPedido.abierto)
                .stream().map(this::toPedidoResponse).toList();
    }

    @Override
    @Transactional
    public PedidoResponse cerrarPedido(Integer id) {
        Pedido p = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
        p.setEstado(Pedido.EstadoPedido.cerrado);
        return toPedidoResponse(pedidoRepository.save(p));
    }

    @Override
    @Transactional
    public PedidoResponse cancelarPedido(Integer id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));

        // Revertir stock
        for (PedidoProducto pp : pedido.getProductos()) {
            Producto prod = pp.getProducto();
            prod.setStockActual(prod.getStockActual().add(pp.getCantidad()));
            productoRepository.save(prod);

            movimientoRepository.save(MovimientoInventario.builder()
                    .producto(prod)
                    .tipo(MovimientoInventario.TipoMovimiento.entrada)
                    .cantidad(pp.getCantidad())
                    .motivo("Cancelación pedido #" + id)
                    .pedido(pedido)
                    .fecha(LocalDateTime.now())
                    .build());
        }

        pedido.setEstado(Pedido.EstadoPedido.cancelado);
        return toPedidoResponse(pedidoRepository.save(pedido));
    }

    // ── Alertas ─────────────────────────────────────────────

    @Override
    public List<AlertaResponse> findAlertasNoLeidas() {
        return alertaRepository.findByLeidaFalseOrderByFechaDesc()
                .stream().map(this::toAlertaResponse).toList();
    }

    @Override
    public long countAlertasNoLeidas() {
        return alertaRepository.countByLeidaFalse();
    }

    @Override
    @Transactional
    public void marcarAlertaLeida(Integer id) {
        alertaRepository.findById(id).ifPresent(a -> {
            a.setLeida(true);
            alertaRepository.save(a);
        });
    }

    @Override
    @Transactional
    public void marcarTodasLeidas() {
        alertaRepository.findByLeidaFalseOrderByFechaDesc().forEach(a -> {
            a.setLeida(true);
            alertaRepository.save(a);
        });
    }

    // ── Helpers ─────────────────────────────────────────────

    private void verificarStockBajo(Producto p) {
        if (p.getStockActual().compareTo(p.getStockMinimo()) <= 0) {
            AlertaStock alerta = AlertaStock.builder()
                    .producto(p)
                    .mensaje("⚠️ Stock bajo: " + p.getNombre() +
                             " — quedan " + p.getStockActual() + " " + p.getUnidad())
                    .leida(false)
                    .fecha(LocalDateTime.now())
                    .build();
            alertaRepository.save(alerta);
        }
    }

    private ProductoResponse toProductoResponse(Producto p) {
        return ProductoResponse.builder()
                .idProducto(p.getIdProducto())
                .nombre(p.getNombre())
                .descripcion(p.getDescripcion())
                .idCategoria(p.getCategoria() != null ? p.getCategoria().getIdCatInsumo() : null)
                .nombreCategoria(p.getCategoria() != null ? p.getCategoria().getNombre() : null)
                .unidad(p.getUnidad())
                .stockActual(p.getStockActual())
                .stockMinimo(p.getStockMinimo())
                .precioUnitario(p.getPrecioUnitario())
                .imagen(p.getImagen())
                .stockBajo(p.getStockActual().compareTo(p.getStockMinimo()) <= 0)
                .build();
    }

    private PedidoResponse toPedidoResponse(Pedido p) {
        return PedidoResponse.builder()
                .idPedido(p.getIdPedido())
                .idReservacion(p.getReservacion() != null
                    ? p.getReservacion().getIdReservacion() : null)
                .nombreCliente(p.getReservacion() != null
                    ? p.getReservacion().getCliente().getNombre() : "Sin reservación")
                .fecha(p.getFecha().toString())
                .estado(p.getEstado().name())
                .total(p.getTotal())
                .notas(p.getNotas())
                .createdAt(p.getCreatedAt() != null ? p.getCreatedAt().toString() : null)
                .productos(p.getProductos().stream().map(pp ->
                    PedidoResponse.ProductoItemResponse.builder()
                            .idProducto(pp.getProducto().getIdProducto())
                            .nombreProducto(pp.getProducto().getNombre())
                            .unidad(pp.getProducto().getUnidad())
                            .cantidad(pp.getCantidad())
                            .precioUnitario(pp.getPrecioUnitario())
                            .subtotal(pp.getSubtotal())
                            .build())
                    .toList())
                .build();
    }

    private AlertaResponse toAlertaResponse(AlertaStock a) {
        return AlertaResponse.builder()
                .idAlerta(a.getIdAlerta())
                .idProducto(a.getProducto().getIdProducto())
                .nombreProducto(a.getProducto().getNombre())
                .mensaje(a.getMensaje())
                .leida(a.getLeida())
                .fecha(a.getFecha().toString())
                .build();
    }
}