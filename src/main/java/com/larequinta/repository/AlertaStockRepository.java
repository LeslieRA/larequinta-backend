// AlertaStockRepository.java
package com.larequinta.repository;
import com.larequinta.entity.AlertaStock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertaStockRepository extends JpaRepository<AlertaStock, Integer> {
    List<AlertaStock> findByLeidaFalseOrderByFechaDesc();
    long countByLeidaFalse();
}