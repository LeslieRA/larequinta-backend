package com.larequinta.mapper;

import java.util.Collections;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.larequinta.dto.response.PagoResponse;
import com.larequinta.dto.response.ReservacionResponse;
import com.larequinta.dto.response.ReservaModificadaResponse;
import com.larequinta.entity.Pago;
import com.larequinta.entity.Reservacion;
import com.larequinta.entity.ReservacionInsumo;
import com.larequinta.entity.ReservacionCatering;
import com.larequinta.entity.ReservacionRestaurante;
import com.larequinta.entity.ReservacionSalon;
import com.larequinta.repository.ReservaModificadaRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ReservacionMapper {

    private final ReservaModificadaRepository reservaModificadaRepository;

    public ReservacionResponse toResponse(Reservacion r) {
        ReservacionResponse.ReservacionResponseBuilder builder = ReservacionResponse.builder()
                .idReservacion(r.getIdReservacion())
                .tipo(r.getClass().getSimpleName()
                        .replace("Reservacion", "")
                        .toLowerCase())
                .fecha(r.getFecha().toString())
                .noPersonas(r.getNoPersonas())
                .estado(r.getEstado().name())
                .precioTotal(r.getPrecioTotal())
                .createdAt(r.getCreatedAt() != null ? r.getCreatedAt().toString() : null)
                .idCliente(r.getCliente().getIdCliente())
                .nombreCliente(r.getCliente().getNombre())

                // ── Historial de modificaciones ──────────────────
                .tieneModificaciones(!reservaModificadaRepository
                        .findByReservacion_IdReservacionOrderByFechaModificacionDesc(
                                r.getIdReservacion())
                        .isEmpty())
                .modificaciones(reservaModificadaRepository
                        .findByReservacion_IdReservacionOrderByFechaModificacionDesc(
                                r.getIdReservacion())
                        .stream()
                        .map(m -> ReservaModificadaResponse.builder()
                                .idReservaModificada(m.getIdReservaModificada())
                                .idReservacion(r.getIdReservacion())
                                .precioAnterior(m.getPrecioAnterior())
                                .descuentoAplicado(m.getDescuentoAplicado())
                                .motivo(m.getMotivo())
                                .autorizadoPor(m.getAutorizadoPor())
                                .fechaModificacion(m.getFechaModificacion().toString())
                                .build())
                        .toList());

        // ── Datos específicos según tipo ──────────────────────
        if (r instanceof ReservacionSalon rs) {
            builder.salon(ReservacionResponse.DatosSalonResponse.builder()
                    .idZona(rs.getZona() != null ? rs.getZona().getIdZona() : null)
                    .nombreZona(rs.getZona() != null ? rs.getZona().getNombre() : null)
                    .horaInicio(rs.getHoraInicio() != null ? rs.getHoraInicio().toString() : null)
                    .horaFin(rs.getHoraFin() != null ? rs.getHoraFin().toString() : null)
                    .duracionHoras(rs.getDuracionHoras())
                    .subtotalZona(rs.getSubtotalZona())
                    .subtotalPaquete(rs.getSubtotalPaquete())
                    .subtotalMenu(rs.getSubtotalMenu())
                    .subprecio(rs.getSubprecio())
                    .build());

        } else if (r instanceof ReservacionCatering rc) {
            builder.catering(ReservacionResponse.DatosCateringResponse.builder()
                    .lugar(rc.getLugar())
                    .horaInicio(rc.getHoraInicio() != null ? rc.getHoraInicio().toString() : null)
                    .horaFin(rc.getHoraFin() != null ? rc.getHoraFin().toString() : null)
                    .duracionHoras(rc.getDuracionHoras())
                    .subtotalBase(rc.getSubtotalBase())
                    .subtotalPaquete(rc.getSubtotalPaquete())
                    .subtotalMenu(rc.getSubtotalMenu())
                    .subprecio(rc.getSubprecio())
                    .build());

        } else if (r instanceof ReservacionRestaurante rr) {
            builder.restaurante(ReservacionResponse.DatosRestauranteResponse.builder()
                    .horaLlegada(rr.getHoraLlegada() != null ? rr.getHoraLlegada().toString() : null)
                    .subtotalMenu(rr.getSubtotalMenu())
                    .subprecio(rr.getSubprecio())
                    .build());
        }

        // ── Platillos ─────────────────────────────────────────
        builder.platillos(r.getPlatillos() != null
                ? r.getPlatillos().stream()
                    .map(rm -> ReservacionResponse.PlatilloResponse.builder()
                            .idMenu(rm.getMenu().getIdMenu())
                            .nombrePlatillo(rm.getMenu().getNombre())
                            .cantidad(rm.getCantidad())
                            .precioUnitario(rm.getPrecioUnitario())
                            .subtotal(rm.getSubtotal())
                            .build())
                    .collect(Collectors.toList())
                : Collections.emptyList());

        // ── Insumos ───────────────────────────────────────────
        builder.insumos(r.getInsumos() != null
                ? r.getInsumos().stream()
                    .map(ri -> ReservacionResponse.InsumoResponse.builder()
                            .idInsumo(ri.getInsumo().getIdInsumo())
                            .nombre(ri.getInsumo().getNombre())
                            .cantidad(ri.getCantidad())
                            .precioUnitario(ri.getPrecioUnitario())
                            .subtotal(ri.getSubtotal())
                            .imagen(ri.getInsumo().getImagen())
                            .build())
                    .collect(Collectors.toList())
                : Collections.emptyList());

        // ── Pago ──────────────────────────────────────────────
        if (r.getPago() != null) {
            Pago p = r.getPago();
            builder.pago(PagoResponse.builder()
                    .idPago(p.getIdPago())
                    .idReservacion(r.getIdReservacion())
                    .codigoPago(p.getCodigoPago())
                    .fechaGeneracion(p.getFechaGeneracion() != null
                            ? p.getFechaGeneracion().toString() : null)
                    .fechaLimite(p.getFechaLimite() != null
                            ? p.getFechaLimite().toString() : null)
                    .fechaPago(p.getFechaPago() != null
                            ? p.getFechaPago().toString() : null)
                    .estado(p.getEstado().name())
                    .monto(p.getMonto())
                    .registradoPor(p.getRegistradoPor())
                    .notasPago(p.getNotasPago())
                    .build());
        }

        return builder.build();
    }
}