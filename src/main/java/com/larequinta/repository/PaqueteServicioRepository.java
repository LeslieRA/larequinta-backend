package com.larequinta.repository;
 
import com.larequinta.entity.PaqueteServicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
 
import java.util.List;
 
public interface PaqueteServicioRepository extends JpaRepository<PaqueteServicio, Integer> {
 
    List<PaqueteServicio> findByPaquete_IdPaquete(Integer idPaquete);
 
    // @Modifying + @Query fuerza el DELETE directo en BD sin pasar por caché de Hibernate
    @Modifying
    @Query("DELETE FROM PaqueteServicio ps WHERE ps.paquete.idPaquete = :idPaquete")
    void deleteByPaquete_IdPaquete(@Param("idPaquete") Integer idPaquete);
}
 