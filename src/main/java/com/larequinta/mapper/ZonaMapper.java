package com.larequinta.mapper;

import com.larequinta.dto.request.ZonaRequest;
import com.larequinta.dto.response.ZonaResponse;
import com.larequinta.entity.Zona;
import org.springframework.stereotype.Component;

@Component
public class ZonaMapper {

    public Zona toEntity(ZonaRequest req) {
        return Zona.builder()
                .nombre(req.getNombre())
                .tipo(req.getTipo())
                .capacidad(req.getCapacidad())
                .precioRenta(req.getPrecioRenta())
                .descripcion(req.getDescripcion())
                .activo(req.getActivo() != null ? req.getActivo() : true)
                .imagen(req.getImagen())
                .build();
    }

    public ZonaResponse toResponse(Zona z) {
        return ZonaResponse.builder()
                .idZona(z.getIdZona())
                .nombre(z.getNombre())
                .tipo(z.getTipo().name())
                .capacidad(z.getCapacidad())
                .precioRenta(z.getPrecioRenta())
                .descripcion(z.getDescripcion())
                .activo(z.getActivo())
                .imagen(z.getImagen())
                .build();
    }

    public void updateEntity(Zona entity, ZonaRequest req) {
        entity.setNombre(req.getNombre());
        entity.setTipo(req.getTipo());
        entity.setCapacidad(req.getCapacidad());
        entity.setPrecioRenta(req.getPrecioRenta());
        entity.setDescripcion(req.getDescripcion());
        entity.setActivo(req.getActivo() != null ? req.getActivo() : true);
        entity.setImagen(req.getImagen());
    }
}