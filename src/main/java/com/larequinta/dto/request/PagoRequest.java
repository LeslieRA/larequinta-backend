package com.larequinta.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoRequest {

    @NotBlank(message = "El codigo de pago es obligatorio")
    private String codigoPago;

    @NotBlank(message = "El nombre del admin es obligatorio")
    private String registradoPor;

    private String notasPago;
}