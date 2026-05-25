package com.larequinta.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReservacionSalonRequest {

    @NotNull(message = "Los datos del cliente son obligatorios")
    @Valid
    private ReservacionRestauranteRequest.ClienteData cliente;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "El numero de personas es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 persona")
    private Integer noPersonas;

    @NotNull(message = "La zona es obligatoria")
    private Integer idZona;

    private Integer idPaquete;

    @NotNull(message = "La hora de inicio es obligatoria")
    private LocalTime horaInicio;

    private Integer duracionHoras = 6;

    @Builder.Default
    private List<PlatilloRequest> platillos = new ArrayList<>();

    @Builder.Default
    private List<InsumoRequest> insumos = new ArrayList<>();   // ← NUEVO

    private java.math.BigDecimal precioPersonalizado;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class PlatilloRequest {
        @NotNull(message = "El platillo es obligatorio")
        private Integer idMenu;
        @NotNull @Min(value = 1, message = "La cantidad debe ser mayor a 0")
        private Integer cantidad;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class InsumoRequest {                        // ← NUEVO
        @NotNull private Integer idInsumo;
        @NotNull @Min(1) private Integer cantidad;
    }
}