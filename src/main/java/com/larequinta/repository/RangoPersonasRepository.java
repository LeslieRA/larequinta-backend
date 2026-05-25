package com.larequinta.repository;

import com.larequinta.entity.RangoPersonas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface RangoPersonasRepository extends JpaRepository<RangoPersonas, Integer> {

    List<RangoPersonas> findByActivoTrueOrderByPersonasMinAsc();

    @Query("SELECT r FROM RangoPersonas r WHERE r.activo = true " +
           "AND r.personasMin <= :personas AND r.personasMax >= :personas " +
           "ORDER BY r.personasMin ASC")
    List<RangoPersonas> findRangosParaPersonas(@Param("personas") Integer personas);
}