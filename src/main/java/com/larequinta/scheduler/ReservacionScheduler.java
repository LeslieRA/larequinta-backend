package com.larequinta.scheduler;

import com.larequinta.entity.NotificacionReservacion;
import com.larequinta.entity.Reservacion;
import com.larequinta.repository.NotificacionReservacionRepository;
import com.larequinta.repository.ReservacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReservacionScheduler {

    private final ReservacionRepository              reservacionRepository;
    private final NotificacionReservacionRepository  notifRepository;

    // Corre todos los días a las 8am
    @Scheduled(cron = "0 0 8 * * *")
    public void notificarEventosProximos() {
        LocalDate manana = LocalDate.now().plusDays(1);

        List<Reservacion> proximas = reservacionRepository.findByFecha(manana)
                .stream()
                .filter(r -> r.getEstado() != Reservacion.EstadoReservacion.cancelada)
                .toList();

        for (Reservacion r : proximas) {
            notifRepository.save(NotificacionReservacion.builder()
                    .reservacion(r)
                    .tipo(NotificacionReservacion.TipoNotificacion.proximaFecha)
                    .mensaje("⏰ Evento mañana — " + r.getCliente().getNombre() +
                             " · " + r.getFecha() + " · " +
                             r.getClass().getSimpleName()
                               .replace("Reservacion","").toLowerCase())
                    .leida(false)
                    .fecha(LocalDateTime.now())
                    .build());
        }
    }
}