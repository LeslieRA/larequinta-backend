package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rango_personas")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class RangoPersonas {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rango")
    private Integer idRango;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "personas_min", nullable = false)
    private Integer personasMin;

    @Column(name = "personas_max", nullable = false)
    private Integer personasMax;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Boolean activo = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "rango_zona",
        joinColumns = @JoinColumn(name = "id_rango"),
        inverseJoinColumns = @JoinColumn(name = "id_zona")
    )
    @Builder.Default
    private List<Zona> zonas = new ArrayList<>();
}