package com.larequinta.dto.request;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.larequinta.entity.Menu;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuRequest {

    @NotNull(message = "La categoria es obligatoria")
    private Integer idCategoria;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String nombre;

    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    private BigDecimal precio;

    private String imagen;

    private Menu.EstadoMenu estado = Menu.EstadoMenu.activo;
    
 // Agrega este campo al final
    @Builder.Default
    private List<String> tipos = new ArrayList<>();
    // Valores posibles: "salon", "catering", "restaurante"
}