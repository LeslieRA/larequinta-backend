package com.larequinta.mapper;

import org.springframework.stereotype.Component;

import com.larequinta.dto.request.MenuRequest;
import com.larequinta.dto.response.MenuResponse;
import com.larequinta.entity.CategoriaMenu;
import com.larequinta.entity.Menu;
import com.larequinta.repository.MenuTipoRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MenuMapper {

    private final MenuTipoRepository menuTipoRepository;

    public Menu toEntity(MenuRequest req, CategoriaMenu categoria) {
        return Menu.builder()
                .categoria(categoria)
                .nombre(req.getNombre())
                .descripcion(req.getDescripcion())
                .precio(req.getPrecio())
                .imagen(req.getImagen())
                .estado(req.getEstado() != null ? req.getEstado() : Menu.EstadoMenu.activo)
                .build();
    }

    public MenuResponse toResponse(Menu m) {
        return MenuResponse.builder()
                .idMenu(m.getIdMenu())
                .idCategoria(m.getCategoria().getIdCategoria())
                .nombreCategoria(m.getCategoria().getNombre())
                .nombre(m.getNombre())
                .descripcion(m.getDescripcion())
                .precio(m.getPrecio())
                .imagen(m.getImagen())
                .estado(m.getEstado().name())
                .tipos(menuTipoRepository.findByMenu_IdMenu(m.getIdMenu())
                        .stream()
                        .map(mt -> mt.getTipoReservacion().name())
                        .toList())
                .build();
    }

    public void updateEntity(Menu entity, MenuRequest req, CategoriaMenu categoria) {
        entity.setCategoria(categoria);
        entity.setNombre(req.getNombre());
        entity.setDescripcion(req.getDescripcion());
        entity.setPrecio(req.getPrecio());
        entity.setImagen(req.getImagen());
        entity.setEstado(req.getEstado() != null ? req.getEstado() : Menu.EstadoMenu.activo);
    }
}