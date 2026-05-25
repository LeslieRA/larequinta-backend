package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "insumo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Insumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_insumo")
    private Integer idInsumo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cat_insumo", nullable = false)
    private CategoriaInsumo categoriaInsumo;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 40)
    private String unidad;

    @Column(precision = 10, scale = 2)
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(length = 300)
    private String imagen;
    
    @Column(nullable = false)
    private Boolean eliminado = false;
}