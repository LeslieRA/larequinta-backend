package com.larequinta.dto.request;

import com.larequinta.entity.Paquete;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaqueteRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100)
    private String nombre;

    @NotBlank(message = "El tipo es obligatorio")
    private String tipo;
    
    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.0")
    private BigDecimal precioExtra;

    private String descripcion;

    // Zona incluida (opcional)
    private Integer idZona;
    
    @Builder.Default
    private List<Integer> idZonas = new ArrayList<>();

    // Platillos incluidos (opcional)
    @Builder.Default
    private List<PaqueteMenuRequest> platillos = new ArrayList<>();

    // Insumos incluidos (opcional)
    @Builder.Default
    private List<PaqueteInsumoRequest> insumos = new ArrayList<>();

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PaqueteMenuRequest {
        private Integer idMenu;
        private Integer cantidad;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PaqueteInsumoRequest {
        private Integer idInsumo;
        private Integer cantidad;
    }
    
    private String imagen;
    
    @Builder.Default
    private List<Integer> idServicios = new ArrayList<>();

    @Builder.Default
    private List<String> serviciosLibres = new ArrayList<>();
}