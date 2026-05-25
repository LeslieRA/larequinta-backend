package com.larequinta.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.larequinta.dto.request.PaqueteRequest;
import com.larequinta.dto.response.PaqueteResponse;
import com.larequinta.entity.Insumo;
import com.larequinta.entity.Menu;
import com.larequinta.entity.Paquete;
import com.larequinta.entity.PaqueteInsumo;
import com.larequinta.entity.PaqueteMenu;
import com.larequinta.entity.PaqueteServicio;
import com.larequinta.entity.Zona;
import com.larequinta.exception.ResourceNotFoundException;
import com.larequinta.mapper.PaqueteMapper;
import com.larequinta.repository.InsumoRepository;
import com.larequinta.repository.MenuRepository;
import com.larequinta.repository.PaqueteRepository;
import com.larequinta.repository.PaqueteServicioRepository;
import com.larequinta.repository.ServicioRepository;
import com.larequinta.repository.ZonaRepository;
import com.larequinta.service.PaqueteService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaqueteServiceImpl implements PaqueteService {

    private final PaqueteRepository         paqueteRepository;
    private final ZonaRepository            zonaRepository;
    private final MenuRepository            menuRepository;
    private final InsumoRepository          insumoRepository;
    private final PaqueteMapper             paqueteMapper;
    private final ServicioRepository        servicioRepository;
    private final PaqueteServicioRepository paqueteServicioRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<PaqueteResponse> findAll() {
        return paqueteRepository.findByEliminadoFalse()
                .stream()
                .map(paqueteMapper::toResponse)
                .toList();
    }

    @Override
    public List<PaqueteResponse> findByTipo(Paquete.TipoPaquete tipo) {
        return paqueteRepository.findByTipoAndEliminadoFalse(tipo)
                .stream()
                .map(paqueteMapper::toResponse)
                .toList();
    }

    @Override
    public PaqueteResponse findById(Integer id) {
        Paquete paquete = paqueteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paquete", id));
        return paqueteMapper.toResponse(paquete);
    }

    @Override
    @Transactional
    public PaqueteResponse create(PaqueteRequest request) {
        Paquete nuevo = Paquete.builder()
                .nombre(request.getNombre())
                .tipo(request.getTipo())
                .precioExtra(request.getPrecioExtra())
                .descripcion(request.getDescripcion())
                .imagen(request.getImagen())
                .eliminado(false)
                .build();

        if (request.getIdZona() != null) {
            Zona zona = zonaRepository.findById(request.getIdZona())
                    .orElseThrow(() -> new ResourceNotFoundException("Zona", request.getIdZona()));
            nuevo.setZona(zona);
        }

        if (request.getIdZonas() != null) {
            for (Integer idZona : request.getIdZonas()) {
                Zona zona = zonaRepository.findById(idZona)
                        .orElseThrow(() -> new ResourceNotFoundException("Zona", idZona));
                nuevo.getZonas().add(zona);
            }
        }

        Paquete guardado = paqueteRepository.save(nuevo);

        if (request.getPlatillos() != null) {
            for (PaqueteRequest.PaqueteMenuRequest pm : request.getPlatillos()) {
                Menu menu = menuRepository.findById(pm.getIdMenu())
                        .orElseThrow(() -> new ResourceNotFoundException("Menu", pm.getIdMenu()));
                PaqueteMenu item = PaqueteMenu.builder()
                        .paquete(guardado)
                        .menu(menu)
                        .cantidad(pm.getCantidad())
                        .build();
                guardado.getMenuItems().add(item);
            }
        }

        if (request.getInsumos() != null) {
            for (PaqueteRequest.PaqueteInsumoRequest pi : request.getInsumos()) {
                Insumo insumo = insumoRepository.findById(pi.getIdInsumo())
                        .orElseThrow(() -> new ResourceNotFoundException("Insumo", pi.getIdInsumo()));
                PaqueteInsumo item = PaqueteInsumo.builder()
                        .paquete(guardado)
                        .insumo(insumo)
                        .cantidad(pi.getCantidad())
                        .build();
                guardado.getInsumoItems().add(item);
            }
        }

        Paquete final1 = paqueteRepository.save(guardado);

        // Guardar servicios con flush explícito
        guardarServicios(final1, request.getIdServicios(), request.getServiciosLibres());

        return paqueteMapper.toResponse(final1);
    }

    @Override
    @Transactional
    public PaqueteResponse update(Integer id, PaqueteRequest request) {
        Paquete existente = paqueteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paquete", id));

        existente.setNombre(request.getNombre());
        existente.setTipo(request.getTipo());
        existente.setPrecioExtra(request.getPrecioExtra());
        existente.setDescripcion(request.getDescripcion());
        existente.setImagen(request.getImagen());

        if (request.getIdZona() != null) {
            Zona zona = zonaRepository.findById(request.getIdZona())
                    .orElseThrow(() -> new ResourceNotFoundException("Zona", request.getIdZona()));
            existente.setZona(zona);
        } else {
            existente.setZona(null);
        }

        existente.getZonas().clear();
        if (request.getIdZonas() != null) {
            for (Integer idZona : request.getIdZonas()) {
                Zona zona = zonaRepository.findById(idZona)
                        .orElseThrow(() -> new ResourceNotFoundException("Zona", idZona));
                existente.getZonas().add(zona);
            }
        }

        existente.getMenuItems().clear();
        if (request.getPlatillos() != null) {
            for (PaqueteRequest.PaqueteMenuRequest pm : request.getPlatillos()) {
                Menu menu = menuRepository.findById(pm.getIdMenu())
                        .orElseThrow(() -> new ResourceNotFoundException("Menu", pm.getIdMenu()));
                PaqueteMenu item = PaqueteMenu.builder()
                        .paquete(existente)
                        .menu(menu)
                        .cantidad(pm.getCantidad())
                        .build();
                existente.getMenuItems().add(item);
            }
        }

        existente.getInsumoItems().clear();
        if (request.getInsumos() != null) {
            for (PaqueteRequest.PaqueteInsumoRequest pi : request.getInsumos()) {
                Insumo insumo = insumoRepository.findById(pi.getIdInsumo())
                        .orElseThrow(() -> new ResourceNotFoundException("Insumo", pi.getIdInsumo()));
                PaqueteInsumo item = PaqueteInsumo.builder()
                        .paquete(existente)
                        .insumo(insumo)
                        .cantidad(pi.getCantidad())
                        .build();
                existente.getInsumoItems().add(item);
            }
        }

        Paquete guardado = paqueteRepository.save(existente);

        // Guardar servicios con flush explícito
        guardarServicios(guardado, request.getIdServicios(), request.getServiciosLibres());

        return paqueteMapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        Paquete paquete = paqueteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paquete", id));
        paquete.setEliminado(true);
        paqueteRepository.save(paquete);
    }

    /**
     * Borra todos los servicios del paquete y los reinserta desde cero.
     * Se usa flush() + clear() para forzar que Hibernate ejecute el DELETE
     * en BD ANTES de los nuevos INSERTs, evitando duplicados.
     */
    private void guardarServicios(Paquete paquete, List<Integer> idServicios,
            List<String> serviciosLibres) {

        // 1. Flush: fuerza que Hibernate escriba operaciones pendientes en BD
        entityManager.flush();

        // 2. Borra los registros existentes directamente en BD
        paqueteServicioRepository.deleteByPaquete_IdPaquete(paquete.getIdPaquete());

        // 3. Flush nuevamente para confirmar el DELETE
        entityManager.flush();

        // 4. Clear: limpia el caché de primer nivel de Hibernate
        //    para que no intente re-insertar los registros borrados
        entityManager.clear();

        // 5. Re-obtener el paquete desde BD (el clear lo desconectó)
        Paquete paqueteFresh = paqueteRepository.findById(paquete.getIdPaquete())
                .orElseThrow(() -> new ResourceNotFoundException("Paquete", paquete.getIdPaquete()));

        // 6. Insertar servicios del catálogo (sin duplicados)
        if (idServicios != null) {
            // Deduplicar por si el frontend manda repetidos
            idServicios.stream().distinct().forEach(idServicio ->
                servicioRepository.findById(idServicio).ifPresent(s ->
                    paqueteServicioRepository.save(
                        PaqueteServicio.builder()
                            .paquete(paqueteFresh)
                            .servicio(s)
                            .build()
                    )
                )
            );
        }

        // 7. Insertar servicios libres (texto personalizado)
        if (serviciosLibres != null) {
            for (String desc : serviciosLibres) {
                if (desc != null && !desc.isBlank()) {
                    paqueteServicioRepository.save(
                        PaqueteServicio.builder()
                            .paquete(paqueteFresh)
                            .descripcionLibre(desc.trim())
                            .build()
                    );
                }
            }
        }
    }
}