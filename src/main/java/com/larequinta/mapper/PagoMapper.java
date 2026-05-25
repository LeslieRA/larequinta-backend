package com.larequinta.mapper;

import com.larequinta.dto.response.PagoResponse;
import com.larequinta.entity.Pago;
import org.springframework.stereotype.Component;

@Component
public class PagoMapper {

    public PagoResponse toResponse(Pago p) {
        return PagoResponse.builder()
                .idPago(p.getIdPago())
                .idReservacion(p.getReservacion().getIdReservacion())
                .codigoPago(p.getCodigoPago())
                .fechaGeneracion(p.getFechaGeneracion() != null ? p.getFechaGeneracion().toString() : null)
                .fechaLimite(p.getFechaLimite() != null ? p.getFechaLimite().toString() : null)
                .fechaPago(p.getFechaPago() != null ? p.getFechaPago().toString() : null)
                .estado(p.getEstado().name())
                .monto(p.getMonto())
                .registradoPor(p.getRegistradoPor())
                .notasPago(p.getNotasPago())
                .build();
    }
}