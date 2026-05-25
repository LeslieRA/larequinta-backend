package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "reservacion_restaurante")
@DiscriminatorValue("restaurante")
@Data
@NoArgsConstructor
@SuperBuilder
public class ReservacionRestaurante extends Reservacion {

    @Column(name = "hora_llegada", nullable = false)
    private LocalTime horaLlegada;

    @Column(name = "subtotal_menu", precision = 10, scale = 2)
    private BigDecimal subtotalMenu = BigDecimal.ZERO;

    @Column(name = "subprecio", precision = 10, scale = 2)
    private BigDecimal subprecio = BigDecimal.ZERO;

    @PrePersist
    @PreUpdate
    public void calcular() {
        this.subprecio = this.subtotalMenu;

        // Si el admin fijó un precio personalizado, se usa ese; si no, el calculado
        if (tienePrecioPersonalizado()) {
            this.setPrecioTotal(getPrecioPersonalizado());
        } else {
            this.setPrecioTotal(this.subprecio);
        }
    }
}