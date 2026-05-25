package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "menu_tipo",
       uniqueConstraints = @UniqueConstraint(columnNames = {"id_menu", "tipo_reservacion"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuTipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_menu_tipo")
    private Integer idMenuTipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_menu", nullable = false)
    private Menu menu;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_reservacion", nullable = false)
    private TipoReservacion tipoReservacion;

    public enum TipoReservacion {
        salon, catering, restaurante
    }
}