package com.larequinta.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsumoResponse {
    private Integer idInsumo;
    private Integer idCatInsumo;
    private String nombreCategoria;
    private String nombre;
    private String unidad;
    private BigDecimal precioUnitario;
    private String descripcion;
    private String imagen;
}