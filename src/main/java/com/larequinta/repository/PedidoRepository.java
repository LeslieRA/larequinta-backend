package com.larequinta.repository;
import com.larequinta.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {
    List<Pedido> findByFechaOrderByCreatedAtDesc(LocalDate fecha);
    List<Pedido> findByEstadoOrderByCreatedAtDesc(Pedido.EstadoPedido estado);
}