package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pago")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pago")
    private Integer idPago;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_reservacion", unique = true)
    private Reservacion reservacion;

    @Column(name = "codigo_pago", unique = true, nullable = false, length = 20)
    private String codigoPago;

    @Column(name = "fecha_generacion")
    private LocalDateTime fechaGeneracion;

    @Column(name = "fecha_limite")
    private LocalDateTime fechaLimite;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPago estado = EstadoPago.pendiente;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(name = "registrado_por", length = 120)
    private String registradoPor;

    @Column(name = "notas_pago", columnDefinition = "TEXT")
    private String notasPago;

    @PrePersist
    public void prePersist() {
        this.fechaGeneracion = LocalDateTime.now();
        this.fechaLimite     = this.fechaGeneracion.plusDays(2);
    }

    public enum EstadoPago {
        pendiente, pagado, vencido
    }
}