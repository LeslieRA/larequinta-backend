package com.larequinta.dto.response;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductoResponse {
    private Integer idProducto;
    private String nombre;
    private String descripcion;
    private Integer idCategoria;
    private String nombreCategoria;
    private String unidad;
    private BigDecimal stockActual;
    private BigDecimal stockMinimo;
    private BigDecimal precioUnitario;
    private String imagen;
    private Boolean stockBajo;
}