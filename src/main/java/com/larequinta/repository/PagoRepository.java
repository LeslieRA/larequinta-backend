package com.larequinta.repository;

import com.larequinta.entity.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<Pago, Integer> {

    Optional<Pago> findByCodigoPago(String codigoPago);

    Optional<Pago> findByReservacion_IdReservacion(Integer idReservacion);

    // ← NUEVO — buscar por estado para el cajero
    List<Pago> findByEstado(Pago.EstadoPago estado);

    @Query("SELECT p FROM Pago p " +
           "WHERE p.estado = 'pendiente' " +
           "AND p.fechaLimite < :ahora")
    List<Pago> findVencidos(@Param("ahora") LocalDateTime ahora);
}