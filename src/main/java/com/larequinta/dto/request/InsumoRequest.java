package com.larequinta.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsumoRequest {

    @NotNull(message = "La categoria es obligatoria")
    private Integer idCatInsumo;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    @Size(max = 40)
    private String unidad;

    @DecimalMin(value = "0.0")
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    private String descripcion;
    
    private String imagen;
}