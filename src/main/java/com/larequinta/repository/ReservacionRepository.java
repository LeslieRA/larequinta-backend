package com.larequinta.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.larequinta.entity.Reservacion;
import com.larequinta.entity.ReservacionCatering;
import com.larequinta.entity.ReservacionSalon;

public interface ReservacionRepository extends JpaRepository<Reservacion, Integer> {

    List<Reservacion> findByCliente_IdCliente(Integer idCliente);

    List<Reservacion> findByFecha(LocalDate fecha);

    // Reservaciones de salon en una zona y fecha especifica (para verificar disponibilidad)
    @Query("SELECT r FROM ReservacionSalon r " +
           "WHERE r.zona.idZona = :idZona " +
           "AND r.fecha = :fecha " +
           "AND r.estado <> 'cancelada'")
    List<ReservacionSalon> findSalonByZonaAndFecha(
        @Param("idZona") Integer idZona,
        @Param("fecha") LocalDate fecha);
    
    
    @Query("SELECT rc FROM ReservacionCatering rc " +
    	       "WHERE rc.fecha = :fecha " +
    	       "AND rc.estado <> com.larequinta.entity.Reservacion$EstadoReservacion.cancelada")
    	List<ReservacionCatering> findCateringByFecha(@Param("fecha") LocalDate fecha);
    
	@Modifying
	@Query("UPDATE Reservacion r SET r.precioTotal = :precio WHERE r.idReservacion = :id")
	void updatePrecioTotal(@Param("id") Integer id, @Param("precio") java.math.BigDecimal precio);
}	