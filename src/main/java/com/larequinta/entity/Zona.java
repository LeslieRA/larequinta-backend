package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "zona")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Zona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_zona")
    private Integer idZona;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoZona tipo;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(name = "precio_renta", precision = 10, scale = 2)
    private BigDecimal precioRenta = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false)
    private Boolean activo = true;

    public enum TipoZona {
        evento, restaurante
    }
    
    @Column(length = 300)
    private String imagen;
}