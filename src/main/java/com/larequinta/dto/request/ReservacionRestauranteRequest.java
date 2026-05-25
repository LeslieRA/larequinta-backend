package com.larequinta.dto.request;
 
import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
 
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservacionRestauranteRequest {
 
    @NotNull(message = "Los datos del cliente son obligatorios")
    @Valid
    private ClienteData cliente;
 
    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;
 
    @NotNull(message = "El numero de personas es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 persona")
    private Integer noPersonas;
 
    @NotNull(message = "La hora de llegada es obligatoria")
    private LocalTime horaLlegada;
 
    private java.math.BigDecimal precioPersonalizado;
 
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClienteData {
 
        @NotBlank(message = "El nombre es obligatorio")
        private String nombre;
 
        @NotBlank(message = "El telefono es obligatorio")
        private String telefono;
 
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Correo invalido")
        private String correo;
 
        private String notas;
    }
}