package com.larequinta.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.larequinta.entity.CategoriaMenu;

public interface CategoriaMenuRepository extends JpaRepository<CategoriaMenu, Integer> {
	
	List<CategoriaMenu> findByEliminadoFalse();
}