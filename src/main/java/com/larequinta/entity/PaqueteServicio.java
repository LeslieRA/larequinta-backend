package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "paquete_servicio")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PaqueteServicio {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete_servicio")
    private Integer idPaqueteServicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paquete", nullable = false)
    private Paquete paquete;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_servicio")
    private Servicio servicio;

    @Column(name = "descripcion_libre", length = 300)
    private String descripcionLibre;
}