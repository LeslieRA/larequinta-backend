package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "paquete_menu")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaqueteMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete_menu")
    private Integer idPaqueteMenu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paquete", nullable = false)
    private Paquete paquete;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_menu", nullable = false)
    private Menu menu;

    @Column(nullable = false)
    private Integer cantidad = 1;
}