package com.larequinta.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.larequinta.entity.Paquete;

public interface PaqueteRepository extends JpaRepository<Paquete, Integer> {

   ;    
    List<Paquete> findByEliminadoFalse();
    List<Paquete> findByTipoAndEliminadoFalse(Paquete.TipoPaquete tipo);
}