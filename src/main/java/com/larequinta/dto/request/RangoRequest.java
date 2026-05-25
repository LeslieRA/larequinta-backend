package com.larequinta.dto.request;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RangoRequest {
    private String nombre;
    private Integer personasMin;
    private Integer personasMax;
    private BigDecimal precio;
    private Boolean activo;
    private List<Integer> idZonas;
}