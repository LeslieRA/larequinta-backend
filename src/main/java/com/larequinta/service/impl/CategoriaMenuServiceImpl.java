package com.larequinta.service.impl;

import com.larequinta.dto.request.CategoriaMenuRequest;
import com.larequinta.dto.response.CategoriaMenuResponse;
import com.larequinta.entity.CategoriaMenu;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.CategoriaMenuMapper;
import com.larequinta.repository.CategoriaMenuRepository;
import com.larequinta.service.CategoriaMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaMenuServiceImpl implements CategoriaMenuService {

    private final CategoriaMenuRepository categoriaMenuRepository;
    private final CategoriaMenuMapper categoriaMenuMapper;

    @Override
    public List<CategoriaMenuResponse> findAll() {
        return categoriaMenuRepository.findByEliminadoFalse()
                .stream()
                .map(categoriaMenuMapper::toResponse)
                .toList();
    }

    @Override
    public CategoriaMenuResponse findById(Integer id) {
        CategoriaMenu categoria = categoriaMenuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaMenu", id));
        return categoriaMenuMapper.toResponse(categoria);
    }

    @Override
    @Transactional
    public CategoriaMenuResponse create(CategoriaMenuRequest request) {
        CategoriaMenu nueva = categoriaMenuMapper.toEntity(request);
        nueva.setEliminado(false); // ← agregar esta línea
        return categoriaMenuMapper.toResponse(categoriaMenuRepository.save(nueva));
    }

    @Override
    @Transactional
    public CategoriaMenuResponse update(Integer id, CategoriaMenuRequest request) {
        CategoriaMenu existente = categoriaMenuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaMenu", id));
        categoriaMenuMapper.updateEntity(existente, request);
        return categoriaMenuMapper.toResponse(categoriaMenuRepository.save(existente));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        CategoriaMenu cat = categoriaMenuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CategoriaMenu", id));
        cat.setEliminado(true);
        categoriaMenuRepository.save(cat);
    }
}