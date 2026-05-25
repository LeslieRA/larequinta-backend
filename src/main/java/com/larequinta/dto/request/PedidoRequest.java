package com.larequinta.dto.request;
import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PedidoRequest {
    private Integer idReservacion;
    private String notas;
    private String usuario;
    private List<ProductoItem> productos;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class ProductoItem {
        private Integer idProducto;
        private java.math.BigDecimal cantidad;
    }
}