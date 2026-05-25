package com.larequinta.repository;

import com.larequinta.entity.FechaBloqueada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface FechaBloqueadaRepository extends JpaRepository<FechaBloqueada, Integer> {

    // Verifica si una fecha cae dentro de algún bloqueo
    @Query("SELECT f FROM FechaBloqueada f " +
           "WHERE :fecha BETWEEN f.fechaInicio AND f.fechaFin")
    List<FechaBloqueada> findByFecha(@Param("fecha") LocalDate fecha);
}