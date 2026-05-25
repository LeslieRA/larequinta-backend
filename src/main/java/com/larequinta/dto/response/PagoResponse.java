package com.larequinta.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoResponse {

    private Integer idPago;
    private Integer idReservacion;
    private String codigoPago;
    private String fechaGeneracion;
    private String fechaLimite;
    private String fechaPago;
    private String estado;
    private BigDecimal monto;
    private String registradoPor;
    private String notasPago;
}