package com.larequinta.dto.response;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponse {

    private Integer idCliente;
    private String nombre;
    private String telefono;
    private String correo;
    private String notas;
    private String createdAt;
}