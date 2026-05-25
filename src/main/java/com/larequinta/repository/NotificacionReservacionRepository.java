package com.larequinta.repository;

import com.larequinta.entity.NotificacionReservacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacionReservacionRepository
        extends JpaRepository<NotificacionReservacion, Integer> {

    List<NotificacionReservacion> findByLeidaFalseOrderByFechaDesc();
    long countByLeidaFalse();
}