package com.larequinta.repository;

import com.larequinta.entity.Zona;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ZonaRepository extends JpaRepository<Zona, Integer> {

    List<Zona> findByTipo(Zona.TipoZona tipo);
    List<Zona> findByActivoTrue();
}