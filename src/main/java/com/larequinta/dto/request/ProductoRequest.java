package com.larequinta.dto.request;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductoRequest {
    private String nombre;
    private String descripcion;
    private Integer idCategoria;
    private String unidad;
    private BigDecimal stockActual;
    private BigDecimal stockMinimo;
    private BigDecimal precioUnitario;
    private String imagen;
}