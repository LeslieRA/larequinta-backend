package com.larequinta.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "paquete")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paquete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete")
    private Integer idPaquete;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String tipo;

    @Column(name = "precio_extra", precision = 10, scale = 2)
    private BigDecimal precioExtra = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_zona")
    private Zona zona;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "paquete_zona",
        joinColumns = @JoinColumn(name = "id_paquete"),
        inverseJoinColumns = @JoinColumn(name = "id_zona")
    )
    @Builder.Default
    private List<Zona> zonas = new ArrayList<>();

    @OneToMany(mappedBy = "paquete", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PaqueteMenu> menuItems = new ArrayList<>();

    @OneToMany(mappedBy = "paquete", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PaqueteInsumo> insumoItems = new ArrayList<>();

    public enum TipoPaquete {
        Salon, Catering
    }
    
    @Column(length = 300)
    private String imagen;
    
    @Column(nullable = false)
    private Boolean eliminado = false;
    
    @OneToMany(mappedBy = "paquete", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PaqueteServicio> servicios = new ArrayList<>();
}