package com.larequinta.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larequinta.dto.request.AutorizacionRequest;
import com.larequinta.dto.request.ReservacionCateringRequest;
import com.larequinta.dto.request.ReservacionRestauranteRequest;
import com.larequinta.dto.request.ReservacionRestauranteRequest.ClienteData;
import com.larequinta.dto.request.ReservacionSalonRequest;
import com.larequinta.dto.response.ReservacionResponse;
import com.larequinta.entity.Cliente;
import com.larequinta.entity.Menu;
import com.larequinta.entity.NotificacionReservacion;
import com.larequinta.entity.Pago;
import com.larequinta.entity.Paquete;
import com.larequinta.entity.ReservaModificada;
import com.larequinta.entity.Reservacion;
import com.larequinta.entity.ReservacionCatering;
import com.larequinta.entity.Insumo;
import com.larequinta.entity.ReservacionInsumo;
import com.larequinta.entity.ReservacionMenu;
import com.larequinta.entity.ReservacionRestaurante;
import com.larequinta.entity.ReservacionSalon;
import com.larequinta.entity.Zona;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.ReservacionMapper;
import com.larequinta.repository.ClienteRepository;
import com.larequinta.repository.FechaBloqueadaRepository;
import com.larequinta.repository.MenuRepository;
import com.larequinta.repository.NotificacionReservacionRepository;
import com.larequinta.repository.PagoRepository;
import com.larequinta.repository.PaqueteRepository;
import com.larequinta.repository.ReservaModificadaRepository;
import com.larequinta.repository.InsumoRepository;
import com.larequinta.repository.ReservacionInsumoRepository;
import com.larequinta.repository.ReservacionRepository;
import com.larequinta.repository.ZonaRepository;
import com.larequinta.service.ReservacionService;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservacionServiceImpl implements ReservacionService {

    private final ReservacionRepository    reservacionRepository;
    private final ClienteRepository        clienteRepository;
    private final ZonaRepository           zonaRepository;
    private final PaqueteRepository        paqueteRepository;
    private final MenuRepository           menuRepository;
    private final FechaBloqueadaRepository fechaBloqueadaRepository;
    private final PagoRepository           pagoRepository;
    private final ReservacionMapper        reservacionMapper;
    private final InsumoRepository         insumoRepository;
    private final ReservacionInsumoRepository reservacionInsumoRepository;
    private final EntityManager            entityManager;
    private final ReservaModificadaRepository reservaModificadaRepository;

    private final NotificacionReservacionRepository notifReservacionRepository;

    @Override
    public List<ReservacionResponse> findAll() {
        return reservacionRepository.findAll()
                .stream()
                .map(reservacionMapper::toResponse)
                .toList();
    }

    @Override
    public ReservacionResponse findById(Integer id) {
        Reservacion r = reservacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservacion", id));
        return reservacionMapper.toResponse(r);
    }

    @Override
    public List<ReservacionResponse> findByCliente(Integer idCliente) {
        return reservacionRepository.findByCliente_IdCliente(idCliente)
                .stream()
                .map(reservacionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ReservacionResponse crearSalon(ReservacionSalonRequest req) {

        verificarFechaDisponible(req.getFecha());

        int duracion = req.getDuracionHoras() != null ? req.getDuracionHoras() : 4;

        verificarDisponibilidadZona(
            req.getIdZona(), req.getFecha(), req.getHoraInicio(), duracion);

        Cliente cliente = resolverCliente(req.getCliente());

        Zona zona = zonaRepository.findById(req.getIdZona())
                .orElseThrow(() -> new ResourceNotFoundException("Zona", req.getIdZona()));

        Paquete paquete = null;
        if (req.getIdPaquete() != null) {
            paquete = paqueteRepository.findById(req.getIdPaquete())
                    .orElseThrow(() -> new ResourceNotFoundException("Paquete", req.getIdPaquete()));
        }

        ReservacionSalon salon = ReservacionSalon.builder()
                .cliente(cliente)
                .fecha(req.getFecha())
                .noPersonas(req.getNoPersonas())
                .estado(Reservacion.EstadoReservacion.pendiente)
                .zona(zona)
                .paquete(paquete)
                .horaInicio(req.getHoraInicio())
                .duracionHoras(duracion)
                .horaFin(req.getHoraInicio().plusHours(duracion))
                .subtotalZona(zona.getPrecioRenta())
                .subtotalPaquete(paquete != null ? paquete.getPrecioExtra() : java.math.BigDecimal.ZERO)
                .subtotalMenu(java.math.BigDecimal.ZERO)
                .subprecio(java.math.BigDecimal.ZERO)
                .build();

        agregarPlatillos(salon, req.getPlatillos().stream()
                .map(p -> new PlatilloInfo(p.getIdMenu(), p.getCantidad()))
                .toList());

        agregarInsumos(salon, req.getInsumos() == null ? java.util.List.of() :
                req.getInsumos().stream()
                .map(i -> new InsumoInfo(i.getIdInsumo(), i.getCantidad()))
                .toList());

        // ── Precio personalizado del admin (sobreescribe el calculado) ──
        if (req.getPrecioPersonalizado() != null
                && req.getPrecioPersonalizado().compareTo(java.math.BigDecimal.ZERO) > 0) {
            salon.setPrecioPersonalizado(req.getPrecioPersonalizado());
        }

        ReservacionSalon guardada = (ReservacionSalon) reservacionRepository.save(salon);
        generarPago(guardada);
        entityManager.flush();
        entityManager.refresh(guardada);

        generarNotificacionReservacion(guardada, NotificacionReservacion.TipoNotificacion.nueva);

        return reservacionMapper.toResponse(guardada);
    }

    @Override
    @Transactional
    public ReservacionResponse crearCatering(ReservacionCateringRequest req) {

        verificarFechaDisponible(req.getFecha());

        int duracion = req.getDuracionHoras() != null ? req.getDuracionHoras() : 4;

        verificarDisponibilidadCatering(req.getFecha(), req.getHoraInicio(), duracion);

        Cliente cliente = resolverCliente(req.getCliente());

        Paquete paquete = null;
        if (req.getIdPaquete() != null) {
            paquete = paqueteRepository.findById(req.getIdPaquete())
                    .orElseThrow(() -> new ResourceNotFoundException("Paquete", req.getIdPaquete()));
        }

        ReservacionCatering catering = ReservacionCatering.builder()
                .cliente(cliente)
                .fecha(req.getFecha())
                .noPersonas(req.getNoPersonas())
                .estado(Reservacion.EstadoReservacion.pendiente)
                .paquete(paquete)
                .lugar(req.getLugar())
                .horaInicio(req.getHoraInicio())
                .duracionHoras(duracion)
                .horaFin(req.getHoraInicio().plusHours(duracion))
                .subtotalBase(new java.math.BigDecimal("120.00")
                        .multiply(java.math.BigDecimal.valueOf(req.getNoPersonas())))
                .subtotalPaquete(paquete != null ? paquete.getPrecioExtra() : java.math.BigDecimal.ZERO)
                .subtotalMenu(java.math.BigDecimal.ZERO)
                .subprecio(java.math.BigDecimal.ZERO)
                .build();

        agregarPlatillos(catering, req.getPlatillos().stream()
                .map(p -> new PlatilloInfo(p.getIdMenu(), p.getCantidad()))
                .toList());

        agregarInsumos(catering, req.getInsumos() == null ? java.util.List.of() :
                req.getInsumos().stream()
                .map(i -> new InsumoInfo(i.getIdInsumo(), i.getCantidad()))
                .toList());

        // ── Precio personalizado del admin (sobreescribe el calculado) ──
        if (req.getPrecioPersonalizado() != null
                && req.getPrecioPersonalizado().compareTo(java.math.BigDecimal.ZERO) > 0) {
            catering.setPrecioPersonalizado(req.getPrecioPersonalizado());
        }

        ReservacionCatering guardada = (ReservacionCatering) reservacionRepository.save(catering);
        generarPago(guardada);
        entityManager.flush();
        entityManager.refresh(guardada);

        generarNotificacionReservacion(guardada, NotificacionReservacion.TipoNotificacion.nueva);

        return reservacionMapper.toResponse(guardada);
    }

    @Override
    @Transactional
    public ReservacionResponse crearRestaurante(ReservacionRestauranteRequest req) {

        verificarFechaDisponible(req.getFecha());

        Cliente cliente = resolverCliente(req.getCliente());

        ReservacionRestaurante restaurante = ReservacionRestaurante.builder()
                .cliente(cliente)
                .fecha(req.getFecha())
                .noPersonas(req.getNoPersonas())
                .estado(Reservacion.EstadoReservacion.pendiente)
                .horaLlegada(req.getHoraLlegada())
                .subtotalMenu(java.math.BigDecimal.ZERO)
                .subprecio(java.math.BigDecimal.ZERO)
                .build();

        // ── Precio personalizado del admin (sobreescribe el calculado) ──
        if (req.getPrecioPersonalizado() != null
                && req.getPrecioPersonalizado().compareTo(java.math.BigDecimal.ZERO) > 0) {
            restaurante.setPrecioPersonalizado(req.getPrecioPersonalizado());
        }

        ReservacionRestaurante guardada =
            (ReservacionRestaurante) reservacionRepository.save(restaurante);
        generarPago(guardada);
        entityManager.flush();
        entityManager.refresh(guardada);

        generarNotificacionReservacion(guardada, NotificacionReservacion.TipoNotificacion.nueva);

        return reservacionMapper.toResponse(guardada);
    }

    @Override
    @Transactional
    public ReservacionResponse cambiarEstado(Integer id, Reservacion.EstadoReservacion estado) {
        Reservacion r = reservacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservacion", id));
        r.setEstado(estado);
        return reservacionMapper.toResponse(reservacionRepository.save(r));
    }

    @Override
    @Transactional
    public ReservacionResponse autorizar(Integer id, AutorizacionRequest req) {
        Reservacion r = reservacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservacion", id));

        java.math.BigDecimal precioAnterior = r.getPrecioTotal();
        java.math.BigDecimal precioFinal    = r.getPrecioTotal();

        if (req.getPrecioAutorizado() != null
                && req.getPrecioAutorizado().compareTo(java.math.BigDecimal.ZERO) > 0) {
            precioFinal = req.getPrecioAutorizado();
        }

        java.math.BigDecimal descuentoAplicado = null;
        if (req.getDescuentoPorcentaje() != null
                && req.getDescuentoPorcentaje().compareTo(java.math.BigDecimal.ZERO) > 0
                && req.getDescuentoPorcentaje().compareTo(new java.math.BigDecimal("100")) <= 0) {

            java.math.BigDecimal factor = java.math.BigDecimal.ONE
                .subtract(req.getDescuentoPorcentaje()
                    .divide(new java.math.BigDecimal("100"), 4,
                        java.math.RoundingMode.HALF_UP));

            precioFinal = precioFinal.multiply(factor)
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            descuentoAplicado = req.getDescuentoPorcentaje();
        }

        final java.math.BigDecimal precioFinalDefinitivo = precioFinal;
        final java.math.BigDecimal descuentoFinal        = descuentoAplicado;

        r.setPrecioTotal(precioFinalDefinitivo);

        if (req.getNuevaFecha() != null) {
            verificarFechaDisponible(req.getNuevaFecha());
            r.setFecha(req.getNuevaFecha());
        }

        if (r instanceof ReservacionSalon rs) {
            if (req.getNuevaHoraInicio() != null) {
                int dur = req.getNuevaDuracionHoras() != null
                    ? req.getNuevaDuracionHoras() : rs.getDuracionHoras();
                rs.setHoraInicio(req.getNuevaHoraInicio());
                rs.setDuracionHoras(dur);
                rs.setHoraFin(req.getNuevaHoraInicio().plusHours(dur));
            }
            if (req.getNuevaIdZona() != null) {
                Zona zona = zonaRepository.findById(req.getNuevaIdZona())
                        .orElseThrow(() -> new ResourceNotFoundException(
                            "Zona", req.getNuevaIdZona()));
                rs.setZona(zona);
            }
        }

        reservacionRepository.saveAndFlush(r);
        reservacionRepository.updatePrecioTotal(id, precioFinalDefinitivo);
        entityManager.flush();

        if (precioFinalDefinitivo.compareTo(precioAnterior) != 0) {
            ReservaModificada modificacion = ReservaModificada.builder()
                    .reservacion(r)
                    .precioAnterior(precioAnterior)
                    .descuentoAplicado(descuentoFinal)
                    .motivo(req.getNotaAutorizacion() != null
                        ? req.getNotaAutorizacion() : "Sin motivo")
                    .autorizadoPor(req.getAutorizadoPor() != null
                        ? req.getAutorizadoPor() : "Admin")
                    .fechaModificacion(LocalDateTime.now())
                    .build();
            reservaModificadaRepository.saveAndFlush(modificacion);
        }

        entityManager.clear();
        Reservacion recargada = reservacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservacion", id));

        return reservacionMapper.toResponse(recargada);
    }

    // ── Métodos privados ──────────────────────────────────────

    private Cliente resolverCliente(ClienteData data) {
        return clienteRepository.findByCorreo(data.getCorreo())
                .orElseGet(() -> clienteRepository.save(
                    Cliente.builder()
                        .nombre(data.getNombre())
                        .telefono(data.getTelefono())
                        .correo(data.getCorreo())
                        .notas(data.getNotas())
                        .eliminado(false)
                        .build()
                ));
    }

    private void verificarFechaDisponible(LocalDate fecha) {
        if (!fechaBloqueadaRepository.findByFecha(fecha).isEmpty()) {
            throw new IllegalArgumentException(
                "La fecha " + fecha + " no esta disponible para reservaciones");
        }
    }

    // ── Validación salón ────────────────────────────────────
    private void verificarDisponibilidadZona(Integer idZona, LocalDate fecha,
            LocalTime horaInicio, Integer duracionHoras) {

        List<ReservacionSalon> existentes =
            reservacionRepository.findSalonByZonaAndFecha(idZona, fecha);

        if (existentes.size() >= 2) {
            throw new IllegalArgumentException(
                "La zona ya tiene 2 reservaciones para esa fecha. " +
                "Por favor elige otra fecha o zona.");
        }

        LocalTime horaFin = horaInicio.plusHours(duracionHoras);

        for (ReservacionSalon r : existentes) {
            LocalTime inicioExistente = r.getHoraInicio();
            LocalTime finExistente    = r.getHoraFin();

            boolean seCruza;
            if (horaFin.isBefore(horaInicio)) {
                seCruza = horaInicio.isBefore(finExistente) ||
                          horaFin.isAfter(inicioExistente);
            } else if (finExistente.isBefore(inicioExistente)) {
                seCruza = horaFin.isAfter(inicioExistente) ||
                          horaInicio.isBefore(finExistente);
            } else {
                seCruza = horaInicio.isBefore(finExistente) &&
                          horaFin.isAfter(inicioExistente);
            }

            if (seCruza) {
                throw new IllegalArgumentException(
                    "El horario " + horaInicio + " - " + horaFin +
                    " se cruza con una reservación existente (" +
                    inicioExistente + " - " + finExistente + "). " +
                    "Por favor elige otro horario.");
            }
        }
    }

    // ── Validación catering ─────────────────────────────────
    private void verificarDisponibilidadCatering(LocalDate fecha,
            LocalTime horaInicio, Integer duracionHoras) {

        List<ReservacionCatering> existentes =
            reservacionRepository.findCateringByFecha(fecha);

        LocalTime horaFin = horaInicio.plusHours(duracionHoras);

        for (ReservacionCatering r : existentes) {
            LocalTime inicioExistente = r.getHoraInicio();
            LocalTime finExistente    = r.getHoraFin();

            boolean seCruza;
            if (horaFin.isBefore(horaInicio)) {
                seCruza = horaInicio.isBefore(finExistente) ||
                          horaFin.isAfter(inicioExistente);
            } else if (finExistente.isBefore(inicioExistente)) {
                seCruza = horaFin.isAfter(inicioExistente) ||
                          horaInicio.isBefore(finExistente);
            } else {
                seCruza = horaInicio.isBefore(finExistente) &&
                          horaFin.isAfter(inicioExistente);
            }

            if (seCruza) {
                throw new IllegalArgumentException(
                    "Ya existe un servicio de catering el " + fecha +
                    " de " + inicioExistente + " a " + finExistente +
                    ". Por favor elige otro horario.");
            }
        }
    }

    private void agregarPlatillos(Reservacion reservacion, List<PlatilloInfo> platillos) {
        if (platillos == null || platillos.isEmpty()) return;

        java.math.BigDecimal totalMenu = java.math.BigDecimal.ZERO;

        for (PlatilloInfo info : platillos) {
            Menu menu = menuRepository.findById(info.idMenu())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu", info.idMenu()));

            ReservacionMenu rm = ReservacionMenu.builder()
                    .reservacion(reservacion)
                    .menu(menu)
                    .cantidad(info.cantidad())
                    .precioUnitario(menu.getPrecio())
                    .subtotal(menu.getPrecio().multiply(
                            java.math.BigDecimal.valueOf(info.cantidad())))
                    .build();

            reservacion.getPlatillos().add(rm);
            totalMenu = totalMenu.add(rm.getSubtotal());
        }

        if (reservacion instanceof ReservacionSalon rs)          rs.setSubtotalMenu(totalMenu);
        else if (reservacion instanceof ReservacionCatering rc)  rc.setSubtotalMenu(totalMenu);
        else if (reservacion instanceof ReservacionRestaurante rr) rr.setSubtotalMenu(totalMenu);
    }

    private void generarPago(Reservacion reservacion) {
        String fecha    = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long siguiente  = pagoRepository.count() + 1;
        String codigo   = fecha + "-" + String.format("%04d", siguiente);
        LocalDateTime ahora = LocalDateTime.now();

        Pago pago = Pago.builder()
                .reservacion(reservacion)
                .codigoPago(codigo)
                .monto(reservacion.getPrecioTotal())
                .estado(Pago.EstadoPago.pendiente)
                .fechaGeneracion(ahora)
                .fechaLimite(ahora.plusDays(3))
                .build();

        pagoRepository.save(pago);
    }

    private record PlatilloInfo(Integer idMenu, Integer cantidad) {}
    private record InsumoInfo(Integer idInsumo, Integer cantidad) {}

    private void agregarInsumos(Reservacion reservacion, List<InsumoInfo> insumos) {
        if (insumos == null || insumos.isEmpty()) return;

        for (InsumoInfo info : insumos) {
            Insumo insumo = insumoRepository.findById(info.idInsumo())
                    .orElseThrow(() -> new ResourceNotFoundException("Insumo", info.idInsumo()));

            java.math.BigDecimal precio = insumo.getPrecioUnitario() != null
                    ? insumo.getPrecioUnitario() : java.math.BigDecimal.ZERO;

            ReservacionInsumo ri = ReservacionInsumo.builder()
                    .reservacion(reservacion)
                    .insumo(insumo)
                    .cantidad(info.cantidad())
                    .precioUnitario(precio)
                    .subtotal(precio.multiply(java.math.BigDecimal.valueOf(info.cantidad())))
                    .build();

            reservacion.getInsumos().add(ri);
        }
    }

    private void generarNotificacionReservacion(Reservacion r,
            NotificacionReservacion.TipoNotificacion tipo) {
        String msg = switch (tipo) {
            case nueva -> "Nueva reservación de " + r.getCliente().getNombre() +
                          " para el " + r.getFecha() + " (" +
                          r.getClass().getSimpleName().replace("Reservacion","").toLowerCase() + ")";
            case pagada -> "Pago confirmado — " + r.getCliente().getNombre() +
                           " · Reservación #" + r.getIdReservacion();
            case proximaFecha -> "Evento próximo mañana — " + r.getCliente().getNombre() +
                                 " · " + r.getFecha();
        };

        notifReservacionRepository.save(NotificacionReservacion.builder()
                .reservacion(r)
                .tipo(tipo)
                .mensaje(msg)
                .leida(false)
                .fecha(LocalDateTime.now())
                .build());
    }
}