package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "servicio")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Servicio {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio")
    private Integer idServicio;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 10)
    private String icono;

    @Column(nullable = false)
    private Boolean eliminado = false;
}