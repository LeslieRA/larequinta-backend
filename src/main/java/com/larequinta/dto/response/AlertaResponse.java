package com.larequinta.dto.response;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AlertaResponse {
    private Integer idAlerta;
    private Integer idProducto;
    private String nombreProducto;
    private String mensaje;
    private Boolean leida;
    private String fecha;
}