// MovimientoInventarioRepository.java
package com.larequinta.repository;
import com.larequinta.entity.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Integer> {
    List<MovimientoInventario> findByProducto_IdProductoOrderByFechaDesc(Integer idProducto);
    List<MovimientoInventario> findTop50ByOrderByFechaDesc();
}