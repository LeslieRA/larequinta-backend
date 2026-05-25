package com.larequinta.service.impl;

import com.larequinta.dto.request.ClienteRequest;
import com.larequinta.dto.response.ClienteResponse;
import com.larequinta.entity.Cliente;
import com.larequinta.exception.DuplicateResourceException;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.ClienteMapper;
import com.larequinta.repository.ClienteRepository;
import com.larequinta.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Override
    public List<ClienteResponse> findAll() {
        return clienteRepository.findByEliminadoFalse()
                .stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Override
    public ClienteResponse findById(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
        return clienteMapper.toResponse(cliente);
    }

    @Override
    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        if (clienteRepository.existsByCorreo(request.getCorreo())) {
            throw new DuplicateResourceException("Ya existe un cliente con el correo: " + request.getCorreo());
        }
        Cliente nuevo = clienteMapper.toEntity(request);
        return clienteMapper.toResponse(clienteRepository.save(nuevo));
    }

    @Override
    @Transactional
    public ClienteResponse update(Integer id, ClienteRequest request) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
        clienteMapper.updateEntity(existente, request);
        return clienteMapper.toResponse(clienteRepository.save(existente));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
        cliente.setEliminado(true);
        clienteRepository.save(cliente);
    }
}