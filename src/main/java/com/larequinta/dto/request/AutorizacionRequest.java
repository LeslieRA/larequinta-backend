package com.larequinta.dto.request;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutorizacionRequest {

    // Quién hace la modificación y por qué — van a reserva_modificada
    private String autorizadoPor;
    private String notaAutorizacion;

    // Modificaciones de precio
    private BigDecimal precioAutorizado;
    private BigDecimal descuentoPorcentaje;

    // Modificaciones de fecha y horario
    private LocalDate  nuevaFecha;
    private LocalTime  nuevaHoraInicio;
    private Integer    nuevaDuracionHoras;
    private Integer    nuevaIdZona;
}