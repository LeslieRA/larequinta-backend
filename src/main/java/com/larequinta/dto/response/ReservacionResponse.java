package com.larequinta.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservacionResponse {

    private Integer idReservacion;
    private String tipo;
    private String fecha;
    private Integer noPersonas;
    private String estado;
    private BigDecimal precioTotal;
    private String createdAt;

    // Datos del cliente
    private Integer idCliente;
    private String nombreCliente;

    // Datos específicos según tipo
    private DatosSalonResponse       salon;
    private DatosCateringResponse    catering;
    private DatosRestauranteResponse restaurante;

    // Platillos e insumos pedidos
    private List<PlatilloResponse> platillos;
    private List<InsumoResponse>   insumos;   // ← NUEVO

    // Pago asociado
    private PagoResponse pago;

    private Boolean tieneModificaciones;
    private List<ReservaModificadaResponse> modificaciones;

    // ── Inner classes ─────────────────────────────────────

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DatosSalonResponse {
        private Integer idZona;
        private String nombreZona;
        private String horaInicio;
        private String horaFin;
        private Integer duracionHoras;
        private BigDecimal subtotalZona;
        private BigDecimal subtotalPaquete;
        private BigDecimal subtotalMenu;
        private BigDecimal subprecio;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DatosCateringResponse {
        private String lugar;
        private String horaInicio;
        private String horaFin;
        private Integer duracionHoras;
        private BigDecimal subtotalBase;
        private BigDecimal subtotalPaquete;
        private BigDecimal subtotalMenu;
        private BigDecimal subprecio;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DatosRestauranteResponse {
        private String horaLlegada;
        private BigDecimal subtotalMenu;
        private BigDecimal subprecio;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PlatilloResponse {
        private Integer idMenu;
        private String nombrePlatillo;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InsumoResponse {       // ← NUEVO
        private Integer idInsumo;
        private String nombre;
        private Integer cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;
        private String imagen;
    }
}