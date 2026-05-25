package com.larequinta.service;

import com.larequinta.dto.request.ZonaRequest;
import com.larequinta.dto.response.ZonaResponse;
import com.larequinta.entity.Zona;
import java.util.List;

public interface ZonaService {
    List<ZonaResponse> findAll();
    List<ZonaResponse> findByTipo(Zona.TipoZona tipo);
    ZonaResponse findById(Integer id);
    ZonaResponse create(ZonaRequest request);
    ZonaResponse update(Integer id, ZonaRequest request);
    void delete(Integer id);
}