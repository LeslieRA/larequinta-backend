package com.larequinta.dto.request;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ReservacionCateringRequest {

    @NotNull(message = "Los datos del cliente son obligatorios")
    @Valid
    private ReservacionRestauranteRequest.ClienteData cliente;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    @NotNull(message = "El numero de personas es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 persona")
    private Integer noPersonas;

    @NotBlank(message = "El lugar es obligatorio")
    @Size(max = 250)
    private String lugar;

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
        @NotNull private Integer idMenu;
        @NotNull @Min(1) private Integer cantidad;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class InsumoRequest {                        // ← NUEVO
        @NotNull private Integer idInsumo;
        @NotNull @Min(1) private Integer cantidad;
    }
}