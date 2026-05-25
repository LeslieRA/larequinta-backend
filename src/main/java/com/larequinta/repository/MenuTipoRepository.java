package com.larequinta.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.larequinta.entity.MenuTipo;

import jakarta.transaction.Transactional;

public interface MenuTipoRepository extends JpaRepository<MenuTipo, Integer> {
   
    
    List<MenuTipo> findByMenu_IdMenu(Integer idMenu);

    @Modifying
    @Transactional
    @Query("DELETE FROM MenuTipo mt WHERE mt.menu.idMenu = :idMenu")
    void deleteByMenu_IdMenu(@Param("idMenu") Integer idMenu);
}