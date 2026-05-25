package com.larequinta.dto.response;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PedidoResponse {
    private Integer idPedido;
    private Integer idReservacion;
    private String nombreCliente;
    private String fecha;
    private String estado;
    private BigDecimal total;
    private String notas;
    private String createdAt;
    private List<ProductoItemResponse> productos;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProductoItemResponse {
        private Integer idProducto;
        private String nombreProducto;
        private String unidad;
        private BigDecimal cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;
    }
}