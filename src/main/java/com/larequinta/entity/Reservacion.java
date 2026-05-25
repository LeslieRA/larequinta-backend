package com.larequinta.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "reservacion")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo", discriminatorType = DiscriminatorType.STRING)
@Data
@NoArgsConstructor
@SuperBuilder
public abstract class Reservacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reservacion")
    private Integer idReservacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "no_personas", nullable = false)
    private Integer noPersonas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReservacion estado = EstadoReservacion.pendiente;

    @Column(name = "precio_total", precision = 10, scale = 2)
    private BigDecimal precioTotal = BigDecimal.ZERO;

    /**
     * Si el admin establece un precio personalizado, se respeta en calcular().
     * No se persiste en BD — es solo un flag en memoria para el ciclo de vida
     * del objeto antes de guardarse.
     */
    @Transient
    private BigDecimal precioPersonalizado;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "reservacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ReservacionMenu> platillos = new ArrayList<>();

    @OneToOne(mappedBy = "reservacion", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Pago pago;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Devuelve true si el admin fijó un precio personalizado válido.
     */
    public boolean tienePrecioPersonalizado() {
        return this.precioPersonalizado != null
            && this.precioPersonalizado.compareTo(BigDecimal.ZERO) > 0;
    }

    public enum EstadoReservacion {
        pendiente, confirmada, cancelada, cerrada
    }
    
    @OneToMany(mappedBy = "reservacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ReservacionInsumo> insumos = new ArrayList<>();
}