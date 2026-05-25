package com.larequinta.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaqueteResponse {

    private Integer idPaquete;
    private String nombre;
    private String tipo;
    private BigDecimal precioExtra;
    private String descripcion;

    // Zona incluida
    private Integer idZona;
    private String nombreZona;
    
 // DESPUÉS
    private List<ZonaInfo> zonas;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ZonaInfo {
        private Integer idZona;
        private String nombre;
    }

    // Contenido
    private List<PaqueteMenuResponse> platillos;
    private List<PaqueteInsumoResponse> insumos;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaqueteMenuResponse {
        private Integer idMenu;
        private String nombrePlatillo;
        private Integer cantidad;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PaqueteInsumoResponse {
        private Integer idInsumo;
        private String nombreInsumo;
        private Integer cantidad;
    }
    
    private String imagen;
    
    private List<ServicioItem> servicios;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ServicioItem {
        private Integer idServicio;    // null si es libre
        private String nombre;
        private String icono;
        private String descripcionLibre; // null si es del catálogo
    }
}