package com.larequinta.service.impl;

import com.larequinta.dto.request.PagoRequest;
import com.larequinta.dto.response.PagoResponse;
import com.larequinta.entity.Pago;
import com.larequinta.entity.Reservacion;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.PagoMapper;
import com.larequinta.repository.PagoRepository;
import com.larequinta.repository.ReservacionRepository;
import com.larequinta.service.PagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoServiceImpl implements PagoService {

    private final PagoRepository pagoRepository;
    private final ReservacionRepository reservacionRepository;
    private final PagoMapper pagoMapper;

    @Override
    public PagoResponse findByCodigo(String codigo) {
        Pago pago = pagoRepository.findByCodigoPago(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Pago con codigo", codigo));
        return pagoMapper.toResponse(pago);
    }

    @Override
    public PagoResponse findByReservacion(Integer idReservacion) {
        Pago pago = pagoRepository.findByReservacion_IdReservacion(idReservacion)
                .orElseThrow(() -> new ResourceNotFoundException("Pago para reservacion", idReservacion));
        return pagoMapper.toResponse(pago);
    }

    @Override
    @Transactional
    public PagoResponse registrarPago(PagoRequest request) {
        Pago pago = pagoRepository.findByCodigoPago(request.getCodigoPago())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pago con codigo", request.getCodigoPago()));

        if (pago.getEstado() == Pago.EstadoPago.pagado) {
            throw new IllegalArgumentException("Este pago ya fue registrado anteriormente");
        }
        if (pago.getEstado() == Pago.EstadoPago.vencido) {
            throw new IllegalArgumentException("Este codigo de pago esta vencido");
        }

        // Registrar el pago
        pago.setEstado(Pago.EstadoPago.pagado);
        pago.setFechaPago(LocalDateTime.now());
        pago.setRegistradoPor(request.getRegistradoPor());
        pago.setNotasPago(request.getNotasPago());

        // Confirmar la reservacion
        Reservacion reservacion = pago.getReservacion();
        reservacion.setEstado(Reservacion.EstadoReservacion.confirmada);
        reservacionRepository.save(reservacion);

        return pagoMapper.toResponse(pagoRepository.save(pago));
    }

    @Override
    public List<PagoResponse> findVencidos() {
        return pagoRepository.findVencidos(LocalDateTime.now())
                .stream()
                .map(pagoMapper::toResponse)
                .toList();
    }
}