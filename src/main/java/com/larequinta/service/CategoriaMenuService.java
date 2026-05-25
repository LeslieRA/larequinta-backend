package com.larequinta.service;

import com.larequinta.dto.request.CategoriaMenuRequest;
import com.larequinta.dto.response.CategoriaMenuResponse;
import java.util.List;

public interface CategoriaMenuService {
    List<CategoriaMenuResponse> findAll();
    CategoriaMenuResponse findById(Integer id);
    CategoriaMenuResponse create(CategoriaMenuRequest request);
    CategoriaMenuResponse update(Integer id, CategoriaMenuRequest request);
    void delete(Integer id);
}