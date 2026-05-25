package com.larequinta.dto.response;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaMenuResponse {

    private Integer idCategoria;
    private String nombre;
    private String descripcion;
}