package com.larequinta.service;

import com.larequinta.dto.request.MenuRequest;
import com.larequinta.dto.response.MenuResponse;
import com.larequinta.entity.MenuTipo;
import java.util.List;

public interface MenuService {
    List<MenuResponse> findAll();
    List<MenuResponse> findByTipo(MenuTipo.TipoReservacion tipo);
    MenuResponse findById(Integer id);
    MenuResponse create(MenuRequest request);
    MenuResponse update(Integer id, MenuRequest request);
    void delete(Integer id);
}