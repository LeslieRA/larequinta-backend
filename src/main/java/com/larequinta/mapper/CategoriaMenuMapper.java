package com.larequinta.mapper;

import com.larequinta.dto.request.CategoriaMenuRequest;
import com.larequinta.dto.response.CategoriaMenuResponse;
import com.larequinta.entity.CategoriaMenu;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMenuMapper {

    public CategoriaMenu toEntity(CategoriaMenuRequest req) {
        return CategoriaMenu.builder()
                .nombre(req.getNombre())
                .descripcion(req.getDescripcion())
                .build();
    }

    public CategoriaMenuResponse toResponse(CategoriaMenu c) {
        return CategoriaMenuResponse.builder()
                .idCategoria(c.getIdCategoria())
                .nombre(c.getNombre())
                .descripcion(c.getDescripcion())
                .build();
    }

    public void updateEntity(CategoriaMenu entity, CategoriaMenuRequest req) {
        entity.setNombre(req.getNombre());
        entity.setDescripcion(req.getDescripcion());
    }
}