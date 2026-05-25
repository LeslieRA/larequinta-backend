package com.larequinta.service;

import java.util.List;

import com.larequinta.dto.request.AutorizacionRequest;
import com.larequinta.dto.request.ReservacionCateringRequest;
import com.larequinta.dto.request.ReservacionRestauranteRequest;
import com.larequinta.dto.request.ReservacionSalonRequest;
import com.larequinta.dto.response.ReservacionResponse;
import com.larequinta.entity.Reservacion;

import jakarta.persistence.EntityManager;

public interface ReservacionService {
    List<ReservacionResponse> findAll();
    ReservacionResponse findById(Integer id);
    List<ReservacionResponse> findByCliente(Integer idCliente);
    ReservacionResponse crearSalon(ReservacionSalonRequest request);
    ReservacionResponse crearCatering(ReservacionCateringRequest request);
    ReservacionResponse crearRestaurante(ReservacionRestauranteRequest request);
    ReservacionResponse cambiarEstado(Integer id, Reservacion.EstadoReservacion estado);
    ReservacionResponse autorizar(Integer id, AutorizacionRequest request);
    
    

}