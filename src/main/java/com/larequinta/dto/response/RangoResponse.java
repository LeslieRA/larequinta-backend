package com.larequinta.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RangoResponse {
    private Integer idRango;
    private String nombre;
    private Integer personasMin;
    private Integer personasMax;
    private BigDecimal precio;
    private Boolean activo;
    private List<ZonaInfo> zonas;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ZonaInfo {
        private Integer idZona;
        private String nombre;
        private Integer capacidad;
        private String imagen;
    }
}