package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categoria_insumo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaInsumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cat_insumo")
    private Integer idCatInsumo;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Builder.Default
    @Column(nullable = false)
    private Boolean eliminado = false;
}