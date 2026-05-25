package com.larequinta.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservaModificadaResponse {
    private Integer idReservaModificada;
    private Integer idReservacion;
    private BigDecimal precioAnterior;
    private BigDecimal descuentoAplicado;
    private String motivo;
    private String autorizadoPor;
    private String fechaModificacion;
}