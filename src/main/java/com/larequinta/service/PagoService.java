package com.larequinta.service;

import com.larequinta.dto.request.PagoRequest;
import com.larequinta.dto.response.PagoResponse;
import java.util.List;

public interface PagoService {
    PagoResponse findByCodigo(String codigo);
    PagoResponse findByReservacion(Integer idReservacion);
    PagoResponse registrarPago(PagoRequest request);
    List<PagoResponse> findVencidos();
}