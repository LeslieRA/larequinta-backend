package com.larequinta.mapper;

import com.larequinta.dto.request.ClienteRequest;
import com.larequinta.dto.response.ClienteResponse;
import com.larequinta.entity.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequest req) {
        return Cliente.builder()
                .nombre(req.getNombre())
                .telefono(req.getTelefono())
                .correo(req.getCorreo())
                .notas(req.getNotas())
                .build();
    }

    public ClienteResponse toResponse(Cliente c) {
        return ClienteResponse.builder()
                .idCliente(c.getIdCliente())
                .nombre(c.getNombre())
                .telefono(c.getTelefono())
                .correo(c.getCorreo())
                .notas(c.getNotas())
                .createdAt(c.getCreatedAt() != null ? c.getCreatedAt().toString() : null)
                .build();
    }

    public void updateEntity(Cliente entity, ClienteRequest req) {
        entity.setNombre(req.getNombre());
        entity.setTelefono(req.getTelefono());
        entity.setCorreo(req.getCorreo());
        entity.setNotas(req.getNotas());
    }
}