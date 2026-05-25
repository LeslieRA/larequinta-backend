package com.larequinta.repository;

import com.larequinta.entity.ReservaModificada;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservaModificadaRepository extends JpaRepository<ReservaModificada, Integer> {
    List<ReservaModificada> findByReservacion_IdReservacionOrderByFechaModificacionDesc(
        Integer idReservacion);
}