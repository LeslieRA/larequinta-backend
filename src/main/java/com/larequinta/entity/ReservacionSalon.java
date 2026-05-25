package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "reservacion_salon")
@DiscriminatorValue("salon")
@Data
@NoArgsConstructor
@SuperBuilder
public class ReservacionSalon extends Reservacion {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_zona")
    private Zona zona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paquete")
    private Paquete paquete;

    @Column(name = "hora_inicio")
    private LocalTime horaInicio;

    @Column(name = "duracion_horas")
    private Integer duracionHoras = 6;

    @Column(name = "hora_fin")
    private LocalTime horaFin;

    @Column(name = "subtotal_zona", precision = 10, scale = 2)
    private BigDecimal subtotalZona = BigDecimal.ZERO;

    @Column(name = "subtotal_paquete", precision = 10, scale = 2)
    private BigDecimal subtotalPaquete = BigDecimal.ZERO;

    @Column(name = "subtotal_menu", precision = 10, scale = 2)
    private BigDecimal subtotalMenu = BigDecimal.ZERO;

    @Column(name = "subprecio", precision = 10, scale = 2)
    private BigDecimal subprecio = BigDecimal.ZERO;

    @PrePersist
    @PreUpdate
    public void calcular() {
        this.horaFin   = this.horaInicio.plusHours(this.duracionHoras);
        this.subprecio = subtotalZona.add(subtotalPaquete).add(subtotalMenu);

        // Si el admin fijó un precio personalizado, se usa ese; si no, el calculado
        if (tienePrecioPersonalizado()) {
            this.setPrecioTotal(getPrecioPersonalizado());
        } else {
            this.setPrecioTotal(this.subprecio);
        }
    }
}