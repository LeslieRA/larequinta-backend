package com.larequinta.service;

import com.larequinta.dto.request.ClienteRequest;
import com.larequinta.dto.response.ClienteResponse;
import java.util.List;

public interface ClienteService {
    List<ClienteResponse> findAll();
    ClienteResponse findById(Integer id);
    ClienteResponse create(ClienteRequest request);
    ClienteResponse update(Integer id, ClienteRequest request);
    void delete(Integer id);
}