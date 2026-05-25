package com.larequinta.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larequinta.dto.request.MenuRequest;
import com.larequinta.dto.response.MenuResponse;
import com.larequinta.entity.CategoriaMenu;
import com.larequinta.entity.Menu;
import com.larequinta.entity.MenuTipo;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.MenuMapper;
import com.larequinta.repository.CategoriaMenuRepository;
import com.larequinta.repository.MenuRepository;
import com.larequinta.repository.MenuTipoRepository;
import com.larequinta.service.MenuService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;
    private final CategoriaMenuRepository categoriaMenuRepository;
    private final MenuMapper menuMapper;
    private final MenuTipoRepository menuTipoRepository;

    @Override
    public List<MenuResponse> findAll() {
        return menuRepository.findByEliminadoFalse()
                .stream()
                .map(menuMapper::toResponse)
                .toList();
    }

    @Override
    public List<MenuResponse> findByTipo(MenuTipo.TipoReservacion tipo) {
        return menuRepository.findActivosByTipo(tipo)
                .stream()
                .map(menuMapper::toResponse)
                .toList();
    }

    @Override
    public MenuResponse findById(Integer id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", id));
        return menuMapper.toResponse(menu);
    }

    @Override
    @Transactional
    public MenuResponse create(MenuRequest request) {
        CategoriaMenu categoria = categoriaMenuRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaMenu", request.getIdCategoria()));
        Menu nuevo = menuMapper.toEntity(request, categoria);
        nuevo.setEliminado(false); // ← agregar esta línea
        Menu guardado = menuRepository.save(nuevo);

        guardarTipos(guardado, request.getTipos());

        return menuMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public MenuResponse update(Integer id, MenuRequest request) {
        Menu existente = menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", id));
        CategoriaMenu categoria = categoriaMenuRepository.findById(request.getIdCategoria())
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaMenu", request.getIdCategoria()));
        menuMapper.updateEntity(existente, request, categoria);
        Menu guardado = menuRepository.save(existente);

        // Eliminar tipos existentes y forzar flush antes de insertar nuevos
        menuTipoRepository.deleteByMenu_IdMenu(id);
        menuTipoRepository.flush();

        guardarTipos(guardado, request.getTipos());

        return menuMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", id));
        menu.setEliminado(true);
        menuRepository.save(menu);
    }
    
    private void guardarTipos(Menu menu, List<String> tipos) {
        if (tipos == null || tipos.isEmpty()) return;
        for (String tipo : tipos) {
            try {
                MenuTipo mt = MenuTipo.builder()
                        .menu(menu)
                        .tipoReservacion(MenuTipo.TipoReservacion.valueOf(tipo))
                        .build();
                menuTipoRepository.save(mt);
            } catch (IllegalArgumentException ignored) {}
        }
    }
}