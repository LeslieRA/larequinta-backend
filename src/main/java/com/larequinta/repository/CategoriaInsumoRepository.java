package com.larequinta.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.larequinta.entity.CategoriaInsumo;

public interface CategoriaInsumoRepository extends JpaRepository<CategoriaInsumo, Integer> {
	 List<CategoriaInsumo> findByEliminadoFalse();
}