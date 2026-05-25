package com.larequinta.mapper;

import java.util.Collections;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.larequinta.dto.response.PaqueteResponse;
import com.larequinta.entity.Paquete;
import com.larequinta.entity.PaqueteMenu;
import com.larequinta.repository.PaqueteServicioRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PaqueteMapper {

    // ✅ Inyectamos el repositorio para cargar servicios de forma segura
    private final PaqueteServicioRepository paqueteServicioRepository;

    public PaqueteResponse toResponse(Paquete p) {
        if (p == null) return null;

        java.util.List<PaqueteMenu> menuList = p.getMenuItems();

        // ✅ Cargamos servicios directamente desde BD — nunca p.getServicios()
        //    que puede fallar con LazyInitializationException si la sesión cerró
        var serviciosDB = paqueteServicioRepository
                .findByPaquete_IdPaquete(p.getIdPaquete());

        return PaqueteResponse.builder()
                .idPaquete(p.getIdPaquete())
                .nombre(p.getNombre())
                .tipo(p.getTipo())
                .precioExtra(p.getPrecioExtra())
                .descripcion(p.getDescripcion())
                .idZona(p.getZona() != null ? p.getZona().getIdZona() : null)
                .nombreZona(p.getZona() != null ? p.getZona().getNombre() : null)
                .imagen(p.getImagen())

                .zonas(p.getZonas() != null
                    ? p.getZonas().stream().map(z ->
                        PaqueteResponse.ZonaInfo.builder()
                            .idZona(z.getIdZona())
                            .nombre(z.getNombre())
                            .build())
                        .collect(Collectors.toList())
                    : Collections.emptyList())

                .platillos(menuList != null
                    ? menuList.stream().map(pm ->
                        PaqueteResponse.PaqueteMenuResponse.builder()
                            .idMenu(pm.getMenu().getIdMenu())
                            .nombrePlatillo(pm.getMenu().getNombre())
                            .cantidad(pm.getCantidad())
                            .build())
                        .collect(Collectors.toList())
                    : Collections.emptyList())

                .insumos(p.getInsumoItems() != null
                    ? p.getInsumoItems().stream().map(pi ->
                        PaqueteResponse.PaqueteInsumoResponse.builder()
                            .idInsumo(pi.getInsumo().getIdInsumo())
                            .nombreInsumo(pi.getInsumo().getNombre())
                            .cantidad(pi.getCantidad())
                            .build())
                        .collect(Collectors.toList())
                    : Collections.emptyList())

                // ✅ Servicios cargados desde repositorio — nunca desde p.getServicios()
                .servicios(serviciosDB.stream().map(ps ->
                        PaqueteResponse.ServicioItem.builder()
                            .idServicio(ps.getServicio() != null
                                ? ps.getServicio().getIdServicio() : null)
                            .nombre(ps.getServicio() != null
                                ? ps.getServicio().getNombre() : ps.getDescripcionLibre())
                            .descripcionLibre(ps.getDescripcionLibre())
                            .build())
                    .collect(Collectors.toList()))

                .build();
    }
}