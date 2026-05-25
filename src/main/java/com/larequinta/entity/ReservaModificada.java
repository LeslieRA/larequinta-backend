package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "reserva_modificada")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservaModificada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva_modificada")
    private Integer idReservaModificada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reservacion", nullable = false)
    private Reservacion reservacion;

    @Column(name = "precio_anterior", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioAnterior;

    @Column(name = "descuento_aplicado", precision = 5, scale = 2)
    private BigDecimal descuentoAplicado;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String motivo;

    @Column(name = "autorizado_por", nullable = false, length = 120)
    private String autorizadoPor;

    @Column(name = "fecha_modificacion", nullable = false)
    private LocalDateTime fechaModificacion;
}