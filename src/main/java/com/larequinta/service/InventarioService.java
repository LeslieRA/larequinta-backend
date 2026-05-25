package com.larequinta.service;
import com.larequinta.dto.request.*;
import com.larequinta.dto.response.*;
import java.math.BigDecimal;
import java.util.List;

public interface InventarioService {
    // Productos
    List<ProductoResponse> findAllProductos();
    ProductoResponse findProductoById(Integer id);
    ProductoResponse crearProducto(ProductoRequest req);
    ProductoResponse actualizarProducto(Integer id, ProductoRequest req);
    void eliminarProducto(Integer id);
    ProductoResponse ajustarStock(Integer id, BigDecimal cantidad, String motivo, String usuario);

    // Pedidos
    PedidoResponse crearPedido(PedidoRequest req);
    PedidoResponse findPedidoById(Integer id);
    List<PedidoResponse> findPedidosHoy();
    List<PedidoResponse> findPedidosAbiertos();
    PedidoResponse cerrarPedido(Integer id);
    PedidoResponse cancelarPedido(Integer id);

    // Alertas
    List<AlertaResponse> findAlertasNoLeidas();
    long countAlertasNoLeidas();
    void marcarAlertaLeida(Integer id);
    void marcarTodasLeidas();
}