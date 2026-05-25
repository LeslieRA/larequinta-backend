package com.larequinta.repository;

import com.larequinta.entity.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InsumoRepository extends JpaRepository<Insumo, Integer> {
    List<Insumo> findByCategoriaInsumo_IdCatInsumo(Integer idCatInsumo);
    
    List<Insumo> findByEliminadoFalse();
}