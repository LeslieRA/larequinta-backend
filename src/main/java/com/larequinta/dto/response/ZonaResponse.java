package com.larequinta.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZonaResponse {

    private Integer idZona;
    private String nombre;
    private String tipo;
    private Integer capacidad;
    private BigDecimal precioRenta;
    private String descripcion;
    private Boolean activo;
    private String imagen;
}