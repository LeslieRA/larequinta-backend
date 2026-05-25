package com.larequinta.service;

import com.larequinta.dto.request.PaqueteRequest;
import com.larequinta.dto.response.PaqueteResponse;
import com.larequinta.entity.Paquete;
import java.util.List;

public interface PaqueteService {
    List<PaqueteResponse> findAll();
    List<PaqueteResponse> findByTipo(Paquete.TipoPaquete tipo);
    PaqueteResponse findById(Integer id);
    PaqueteResponse create(PaqueteRequest request);
    PaqueteResponse update(Integer id, PaqueteRequest request);
    void delete(Integer id);
}