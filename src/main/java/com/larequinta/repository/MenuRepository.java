package com.larequinta.repository;

import com.larequinta.entity.Menu;
import com.larequinta.entity.MenuTipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MenuRepository extends JpaRepository<Menu, Integer> {

    List<Menu> findByEstado(Menu.EstadoMenu estado);

    // Devuelve solo los platillos activos para un tipo de reservacion
    @Query("SELECT m FROM Menu m JOIN MenuTipo mt ON mt.menu = m " +
           "WHERE mt.tipoReservacion = :tipo AND m.estado = 'activo'")
    List<Menu> findActivosByTipo(@Param("tipo") MenuTipo.TipoReservacion tipo);
    
    List<Menu> findByEliminadoFalse();
}