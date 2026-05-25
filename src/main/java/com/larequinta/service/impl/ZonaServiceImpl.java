package com.larequinta.service.impl;

import com.larequinta.dto.request.ZonaRequest;
import com.larequinta.dto.response.ZonaResponse;
import com.larequinta.entity.Zona;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.ZonaMapper;
import com.larequinta.repository.ZonaRepository;
import com.larequinta.service.ZonaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ZonaServiceImpl implements ZonaService {

    private final ZonaRepository zonaRepository;
    private final ZonaMapper zonaMapper;

    @Override
    public List<ZonaResponse> findAll() {
        return zonaRepository.findAll()
                .stream()
                .map(zonaMapper::toResponse)
                .toList();
    }

    @Override
    public List<ZonaResponse> findByTipo(Zona.TipoZona tipo) {
        return zonaRepository.findByTipo(tipo)
                .stream()
                .map(zonaMapper::toResponse)
                .toList();
    }

    @Override
    public ZonaResponse findById(Integer id) {
        Zona zona = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona", id));
        return zonaMapper.toResponse(zona);
    }

    @Override
    @Transactional
    public ZonaResponse create(ZonaRequest request) {
        Zona nueva = zonaMapper.toEntity(request);
        return zonaMapper.toResponse(zonaRepository.save(nueva));
    }

    @Override
    @Transactional
    public ZonaResponse update(Integer id, ZonaRequest request) {
        Zona existente = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona", id));
        zonaMapper.updateEntity(existente, request);
        return zonaMapper.toResponse(zonaRepository.save(existente));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Zona zona = zonaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zona", id));
        zona.setActivo(false);
        zonaRepository.save(zona);
    }
}